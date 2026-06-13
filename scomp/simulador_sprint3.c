/*
 * simulador.c — Sprint 3 (US105/106/107/108/109/110)
 *
 * Sprint 2 (base):
 * - Processo pai   : lê posições, detecção de violações, relatório.
 * - Processo filho : simula a física de um voo.
 * - Sinais         : SIGINT → paragem ordenada; SIGUSR1 → violação.
 * - US103          : lockstep passo a passo.
 *
 * Sprint 3 — US105:
 * Substituição dos pipes de dados por memória partilhada POSIX.
 *
 *   ShmData       — struct de tamanho fixo, sem ponteiros, alocada via
 *                   shm_open + ftruncate + mmap. Contém:
 *                     flight_status[MAX_FLIGHTS]            — estado actual
 *                     history[MAX_FLIGHTS][MAX_HISTORY_FIXED] — histórico
 *                     history_counts[MAX_FLIGHTS]
 *                     sem_go[MAX_FLIGHTS]                   — pai → filho (pshared)
 *                     sem_done[MAX_FLIGHTS]                 — filho → pai (pshared)
 *                     violation_count, event_count
 *                     events[MAX_VIOLATION_EVENTS]
 *
 *   execute_flight — assinatura alterada:
 *                     execute_flight(plan, shm, idx, config)
 *                   O filho mapeia o mesmo segmento e escreve em shm->flight_status[idx].
 *                   Semáforos sem_go / sem_done substituem o pipe de dados
 *                   e o sem_open nomeado do Sprint 2.
 *
 * Sprint 3 — US106/107/109:
 * - thread_detection  / thread_report  com mutex + cond.
 * - g_shared (SharedThreadData) mantém ponteiros para dentro do shm.
 *
 * Sprint 3 — US110:
 * Thread ambiente (thread_env_fn) no processo pai.
 * - Carrega dados de vento por segmento directamente do CSV de voos
 *   (colunas WindDirectionDeg e WindSpeedKnots exportadas pelo Java).
 * - Sincroniza em lockstep com o main loop via sem_env (pshared no shm).
 * - A cada time step escreve WindData current_wind[MAX_FLIGHTS] no shm.
 * - Os processos filho lêem current_wind[idx] antes de calcular dist_step
 *   e aplicam o vento como componente ao longo da direcção de voo
 *   (ground speed = tas ± wind component).
 *
 * Compilação:
 *   gcc -Wall -Wextra -o simulador simulador.c -lm -lpthread -lrt
 *   (em Linux moderno -lrt pode ser omitido, mas não prejudica)
 */

#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <sys/mman.h>
#include <sys/stat.h>
#include <fcntl.h>
#include <signal.h>
#include <string.h>
#include <math.h>
#include <time.h>
#include <strings.h>
#include <pthread.h>
#include <semaphore.h>

/* ═══════════════════════════════════════════════════════ CONSTANTES */

#define MAX_FLIGHTS          100
#define MAX_SEGMENTS          20
#define MAX_VIOLATIONS         3
#define MAX_VIOLATION_EVENTS 1000

/*
 * US105 — tamanho fixo do histórico no shm.
 * 200 passos × MAX_FLIGHTS × sizeof(FlightStatus) ≈ 200×100×80 = 1.6 MB.
 * Aumenta para 1000 se a máquina tiver RAM suficiente.
 */
#define MAX_HISTORY_FIXED    200

/* US103 — não usado como pipe token, mas mantido para compatibilidade */
#define STEP_TOKEN  ((char)0x01)

/* Nome do segmento POSIX */
#define SHM_NAME  "/aisafe_sim"

/* ═══════════════════════════════════════════════════════ ESTRUTURAS */

/* ─────────────────────────────────────── US110 — WindData
 *
 * Declarada primeiro porque ShmData e SharedThreadData dependem dela.
 * direction_deg : direcção de onde sopra o vento (0=N, 90=E, 180=S, 270=W)
 * speed_ms      : velocidade do vento em m/s (convertida de knots no parse)
 */
typedef struct {
    double direction_deg;
    double speed_ms;
} WindData;

typedef struct {
    double timestep;
    double safety_dist;
    int    max_violations;
    int    max_history;    /* não usado no shm (fixo), mas mantido na CLI */
} GlobalConfig;

typedef struct {
    int    timestep;
    double timestamp_s;
    int    flight_id_a;
    int    flight_id_b;
    double lat_a, lon_a, alt_a, tas_a;
    double lat_b, lon_b, alt_b, tas_b;
    double dist3d_m;
} ViolationEvent;

typedef struct {
    int    flight_id;
    int    phase;         /* 0=climb 1=cruise 2=descend 3=finished -2=aborted */
    double latitude;
    double longitude;
    double altitude_m;
    double ias_knots;
    double tas_ms;
    double remaining_fuel_kg;
    double distance_m;
    int    timestep_n;
} FlightStatus;

/* ─────────────────────────────────────── US105 — STRUCT DO SEGMENTO SHM
 *
 * Sem ponteiros: tudo inline com tamanho fixo.
 * O campo 'done[i]' indica se o voo i já terminou (pai usa para parar
 * de esperar sem_done desse slot).
 */
typedef struct {
    /* Estado actual de cada voo — escrito pelo filho, lido pelo pai */
    FlightStatus flight_status[MAX_FLIGHTS];

    /* Histórico de posições — escrito pelo pai */
    FlightStatus history[MAX_FLIGHTS][MAX_HISTORY_FIXED];
    int          history_counts[MAX_FLIGHTS];

    /* Semáforos inter-processo (pshared = 1)
     *   sem_go[i]   : pai faz post → filho avança um passo
     *   sem_done[i] : filho faz post → pai pode ler o novo estado
     */
    sem_t  sem_go  [MAX_FLIGHTS];
    sem_t  sem_done[MAX_FLIGHTS];

    /* Contadores e eventos de violação (escritos pelo pai/threads) */
    int            violation_count;
    int            event_count;
    ViolationEvent events[MAX_VIOLATION_EVENTS];

    /* Flags de fim por voo (pai marca 1 quando recebe phase 3 ou -2) */
    int  flight_done[MAX_FLIGHTS];

    /* US110 — vento actual por voo, escrito pela thread ambiente a cada passo.
     *
     * Protocolo de sincronização:
     *   sem_env      : pai → thread ambiente (autorizar cálculo do passo)
     *   sem_env_done : thread ambiente → pai (vento escrito, pronto para sem_go)
     *   wind_ready   : flag 1 após carga inicial dos dados de vento
     *
     * O pai faz sem_post(sem_env) → thread ambiente calcula e escreve
     * current_wind[] → sem_post(sem_env_done) → pai faz sem_post(sem_go[i]).
     * Assim o filho lê sempre o vento correcto antes de calcular o passo.
     */
    WindData current_wind[MAX_FLIGHTS];
    sem_t    sem_env;
    sem_t    sem_env_done;
    int      wind_ready;
} ShmData;

/* ─────────────────────────────────────── PARÂMETROS DA AERONAVE */

typedef struct {
    double wing_area;
    double aspect_ratio;
    double oswald_e;
    double empty_weight;
    double payload;
    int    num_engines;
    double tsfc;
    double thrust_v0;
    double thrust_vmax;
} AircraftParams;

typedef struct {
    char   type[32];
    double lat_init, lon_init, alt_init;
    double speed;
    double lat_target, lon_target, alt_target;
    /* US110 — vento por segmento exportado pelo Java (CSV colunas 20-21) */
    double wind_dir_deg;
    double wind_speed_knots;
} FlightSegment;

typedef struct {
    int            flight_id;
    double         initial_fuel;
    AircraftParams aircraft_params;
    int            num_segments;
    FlightSegment  segments[MAX_SEGMENTS];
} FlightPlan;

/* ─────────── US106/107 — dados partilhados entre threads do pai ─────── */

typedef struct {
    FlightStatus  *current;          /* → shm->flight_status            */
    pid_t         *pids;
    int            num_flights;
    FlightStatus (*history)[MAX_HISTORY_FIXED]; /* → shm->history       */
    int           *history_counts;   /* → shm->history_counts           */
    GlobalConfig  *config;

    ViolationEvent *events;          /* → shm->events                   */
    int            *event_count;     /* → shm->event_count              */
    int            *violation_count; /* → shm->violation_count          */

    /* Fila de um slot para US107 */
    ViolationEvent  pending_event;
    int             detection_requested;
    int             violation_available;

    int             sim_done;

    /* US110 — acesso da thread ambiente ao shm e ao array de planos */
    ShmData        *shm;             /* → segmento partilhado               */
    FlightPlan     *plans;           /* → array de planos (leitura)         */
    int             num_flights_env; /* cópia de num_flights para a thread  */
} SharedThreadData;

static pthread_mutex_t g_thread_mutex = PTHREAD_MUTEX_INITIALIZER;
static pthread_cond_t g_cond_detection = PTHREAD_COND_INITIALIZER;
static pthread_cond_t g_cond_report = PTHREAD_COND_INITIALIZER;

static SharedThreadData g_shared;

/* ═══════════════════════════════════════════════════ CONSTANTES FÍSICAS */

#define T0          288.2
#define LAMBDA      -0.0065
#define RHO0          1.2250
#define P0        101325.0
#define R_GAS       287.0
#define GAMMA         1.4
#define G             9.81
#define KNOT          0.51444
#define CD0             0.02
#define THRUST_V_REF    0.9
#define TROPOPAUSE   11000.0

/* ═══════════════════════════════════════════════════════════ SINAIS */

volatile sig_atomic_t g_running      = 1;
volatile sig_atomic_t g_violation    = 0;
volatile sig_atomic_t terminate_flag = 0;

/* shm global acessível no handler de SIGINT do pai */
static ShmData *g_shm     = NULL;
static int      g_shm_fd  = -1;

static void handle_sigint_parent(int sig) {
    (void)sig;
    g_running = 0;
    /* cleanup mínimo no handler — shm_unlink no main depois de waitpid */
}

static void handle_sigusr1(int sig)  { (void)sig; g_violation = 1; }

static void handle_violation_child(int sig) {
    (void)sig;
    const char msg[] =
        "\n[VOO ALERT] SIGUSR1 recebido: Violação de proximidade! "
        "(Outros sinais bloqueados)\n";
    write(STDOUT_FILENO, msg, sizeof(msg) - 1);
}

static void handle_termination_child(int sig) {
    (void)sig;
    const char msg[] =
        "\n[VOO] SIGTERM recebido. A abortar voo e iniciar cleanup...\n";
    write(STDOUT_FILENO, msg, sizeof(msg) - 1);
    terminate_flag = 1;
}

static void handle_sigint_child(int sig) { (void)sig; g_running = 0; }

/* ═══════════════════════════════════════════════════ PARSING CSV */

static int load_flights_from_csv(const char *filepath,
                                  FlightPlan *plans, int *num_flights) {
    FILE *file = fopen(filepath, "r");
    if (!file) { perror("Erro ao abrir ficheiro CSV"); return -1; }

    char line[512];
    *num_flights = 0;
    int is_first_line = 1;

    while (fgets(line, sizeof(line), file)) {
        if (is_first_line && strstr(line, "FlightID")) {
            is_first_line = 0;
            continue;
        }
        is_first_line = 0;

        int    flight_id;
        char   type[32];
        double lat_init, lon_init, alt_init, speed,
               lat_target, lon_target, alt_target, fuel_planeado;

        AircraftParams ap = {
            845.0, 7.53, 0.84, 276800.0, 42800.0, 4, 1.6e-4, 338000.0, 180000.0
        };

        /* US110 — colunas 20-21: WindDirectionDeg, WindSpeedKnots
         * (exportadas pelo Java; fallback 0/0.0 se ausentes ou nulas)
         */
        double wind_dir_deg    = 0.0;
        double wind_speed_knots = 0.0;

        int parsed = sscanf(line,
               "%d,%31[^,],%lf,%lf,%lf,%lf,%lf,%lf,%lf,%lf,%lf,%lf,%lf,%lf,%lf,%d,%lf,%lf,%lf,%lf,%lf",
               &flight_id, type,
               &lat_init, &lon_init, &alt_init,
               &speed,
               &lat_target, &lon_target, &alt_target, &fuel_planeado,
               &ap.wing_area, &ap.aspect_ratio, &ap.oswald_e,
               &ap.empty_weight, &ap.payload, &ap.num_engines,
               &ap.tsfc, &ap.thrust_v0, &ap.thrust_vmax,
               &wind_dir_deg, &wind_speed_knots);

        /* Aceita linhas com ou sem colunas de vento (compatibilidade) */
        if (parsed < 10) continue;

        int plan_idx = -1;
        for (int i = 0; i < *num_flights; i++) {
            if (plans[i].flight_id == flight_id) { plan_idx = i; break; }
        }
        if (plan_idx == -1) {
            if (*num_flights >= MAX_FLIGHTS) {
                fprintf(stderr, "Aviso: Limite máximo de %d voos atingido.\n", MAX_FLIGHTS);
                break;
            }
            plan_idx = *num_flights;
            plans[plan_idx].flight_id    = flight_id;
            plans[plan_idx].num_segments = 0;
            (*num_flights)++;
        }

        if (plans[plan_idx].num_segments == 0) {
            plans[plan_idx].initial_fuel    = fuel_planeado;
            plans[plan_idx].aircraft_params = ap;
        }

        int seg_idx = plans[plan_idx].num_segments;
        if (seg_idx < MAX_SEGMENTS) {
            FlightSegment *seg = &plans[plan_idx].segments[seg_idx];
            strncpy(seg->type, type, sizeof(seg->type) - 1);
            seg->type[31]   = '\0';
            seg->lat_init   = lat_init;
            seg->lon_init   = lon_init;
            seg->alt_init   = alt_init;
            seg->speed      = speed;
            seg->lat_target       = lat_target;
            seg->lon_target       = lon_target;
            seg->alt_target       = alt_target;
            /* US110 — vento por segmento (0/0 se o Java não exportou) */
            seg->wind_dir_deg     = wind_dir_deg;
            seg->wind_speed_knots = wind_speed_knots;
            plans[plan_idx].num_segments++;
        }
    }

    fclose(file);
    return 0;
}

/* ═══════════════════════════════════════════════════════ FÍSICA */

static double isa_temperature(double alt_m) {
    return (alt_m >= TROPOPAUSE) ? 216.7 : T0 + LAMBDA * alt_m;
}

static double isa_density(double alt_m) {
    if (alt_m < TROPOPAUSE) {
        double T       = isa_temperature(alt_m);
        double exp_val = G / (-LAMBDA * R_GAS) - 1.0;
        return RHO0 * pow(T / T0, exp_val);
    }
    double T_trop   = isa_temperature(TROPOPAUSE);
    double exp_val  = G / (-LAMBDA * R_GAS) - 1.0;
    double rho_trop = RHO0 * pow(T_trop / T0, exp_val);
    return rho_trop * exp(-G * (alt_m - TROPOPAUSE) / (R_GAS * 216.7));
}

static double speed_of_sound(double alt_m) {
    return sqrt(GAMMA * R_GAS * isa_temperature(alt_m));
}

static double ias_to_tas(double ias_knots, double alt_m) {
    double ias_ms = ias_knots * KNOT;
    double rho    = isa_density(alt_m);
    return ias_ms * sqrt(RHO0 / rho);
}

static double thrust_at_altitude(double tas_ms, double alt_m, AircraftParams *ap) {
    double mach_sl  = (tas_ms > 0 ? tas_ms / speed_of_sound(alt_m) : 0.0);
    double t_sl     = ap->thrust_v0 +
                      (ap->thrust_vmax - ap->thrust_v0) * (mach_sl / THRUST_V_REF);
    if (t_sl < ap->thrust_vmax) t_sl = ap->thrust_vmax;
    double rho_ratio = isa_density(alt_m) / RHO0;
    return t_sl * pow(rho_ratio, 0.75) * ap->num_engines;
}

static double fuel_flow_kgs(double thrust_n, AircraftParams *ap) {
    return ap->tsfc * thrust_n;
}

static void update_position(double *lat, double *lon,
                             double dest_lat, double dest_lon,
                             double dist_m) {
    const double R = 6371000.0;
    double dlat    = (dest_lat - *lat) * M_PI / 180.0;
    double dlon    = (dest_lon - *lon) * M_PI / 180.0;
    double bearing = atan2(dlon, dlat);
    double d_rad   = dist_m / R;

    *lat += (d_rad * cos(bearing)) * (180.0 / M_PI);
    double cos_lat = cos((*lat) * M_PI / 180.0);
    if (fabs(cos_lat) > 1e-9)
        *lon += (d_rad * sin(bearing)) * (180.0 / M_PI) / cos_lat;
}

/* ═══════════════════════════════════════════════════ PROCESSO FILHO
 *
 * US105 — nova assinatura: recebe ShmData *shm e int idx.
 * Não usa pipe de dados nem sem_open nomeado.
 *
 * Protocolo:
 *   1. sem_wait(&shm->sem_go[idx])   — aguardar autorização do pai
 *   2. calcular passo de física
 *   3. shm->flight_status[idx] = s  — escrever resultado
 *   4. sem_post(&shm->sem_done[idx]) — notificar pai que escreveu
 */
static void execute_flight(FlightPlan *plan, ShmData *shm, int idx,
                            GlobalConfig *config) {
    /* --- Sinais do filho --- */
    struct sigaction sa_int, sa_usr1, sa_term;
    memset(&sa_int,  0, sizeof(sa_int));
    memset(&sa_usr1, 0, sizeof(sa_usr1));
    memset(&sa_term, 0, sizeof(sa_term));

    sa_int.sa_handler  = handle_sigint_child;
    sa_int.sa_flags    = SA_RESTART;

    sa_usr1.sa_handler = handle_violation_child;
    sa_usr1.sa_flags   = SA_RESTART;
    sigfillset(&sa_usr1.sa_mask);

    sa_term.sa_handler = handle_termination_child;
    sa_term.sa_flags   = 0;
    sigemptyset(&sa_term.sa_mask);

    sigaction(SIGINT,  &sa_int,  NULL);
    sigaction(SIGUSR1, &sa_usr1, NULL);
    sigaction(SIGTERM, &sa_term, NULL);

    /* --- Estado inicial --- */
    FlightStatus s;
    memset(&s, 0, sizeof(s));
    s.flight_id = plan->flight_id;
    s.phase     = 0;

    if (plan->num_segments == 0) {
        const char msg[] = "\n[VOO] Erro: Plano de voo sem segmentos.\n";
        write(STDOUT_FILENO, msg, sizeof(msg) - 1);
        s.phase = -2;
        shm->flight_status[idx] = s;
        sem_post(&shm->sem_done[idx]);
        exit(EXIT_FAILURE);
    }

    s.latitude          = plan->segments[0].lat_init;
    s.longitude         = plan->segments[0].lon_init;
    s.altitude_m        = plan->segments[0].alt_init;
    s.ias_knots         = plan->segments[0].speed;
    s.tas_ms            = ias_to_tas(s.ias_knots, s.altitude_m);
    s.remaining_fuel_kg = plan->initial_fuel;
    s.distance_m        = 0.0;
    s.timestep_n        = 0;

    int current_seg_idx = 0;
    AircraftParams *ap  = &plan->aircraft_params;

    /* ─── LOOP PRINCIPAL ──────────────────────────────────────────── */
    while (g_running && !terminate_flag &&
           s.remaining_fuel_kg > 0.0 &&
           current_seg_idx < plan->num_segments) {

        /* US108 — aguardar autorização do pai (sem_go, pshared) */
        while (sem_wait(&shm->sem_go[idx]) == -1) {
            if (terminate_flag || !g_running) break;
        }
        if (terminate_flag || !g_running) break;

        FlightSegment *seg = &plan->segments[current_seg_idx];

        if      (strcasecmp(seg->type, "Climb")   == 0) s.phase = 0;
        else if (strcasecmp(seg->type, "Cruise")  == 0) s.phase = 1;
        else if (strcasecmp(seg->type, "Descend") == 0) s.phase = 2;
        else    s.phase = -1;

        double dh_dt = 0.0, dist_step = 0.0, fuel_step = 0.0;

        switch (s.phase) {

        /* Climb */
        case 0: {
            s.ias_knots = seg->speed;
            s.tas_ms    = ias_to_tas(s.ias_knots, s.altitude_m);
            double rho  = isa_density(s.altitude_m);
            double cl   = 2.0 * (ap->empty_weight + ap->payload + s.remaining_fuel_kg)
                          * G / (rho * s.tas_ms * s.tas_ms * ap->wing_area);
            double cd   = CD0 + cl*cl / (M_PI * ap->aspect_ratio * ap->oswald_e);
            double drag = 0.5 * rho * s.tas_ms * s.tas_ms * ap->wing_area * cd;
            double thr  = thrust_at_altitude(s.tas_ms, s.altitude_m, ap);
            double mass = ap->empty_weight + ap->payload + s.remaining_fuel_kg;
            dh_dt       = (thr - drag) / (mass * G / s.tas_ms);
            if (dh_dt <  0.5) dh_dt =  0.5;
            if (dh_dt > 30.0) dh_dt = 30.0;
            double horiz_v = sqrt(fmax(0.0, s.tas_ms*s.tas_ms - dh_dt*dh_dt));
            dist_step      = horiz_v * config->timestep;
            fuel_step      = fuel_flow_kgs(thr, ap) * config->timestep;
            s.altitude_m  += dh_dt * config->timestep;
            if (s.altitude_m >= seg->alt_target) {
                s.altitude_m = seg->alt_target;
                current_seg_idx++;
            }
            break;
        }

        /* Cruise */
        case 1: {
            s.ias_knots = seg->speed;
            s.tas_ms    = ias_to_tas(s.ias_knots, s.altitude_m);
            double thr  = thrust_at_altitude(s.tas_ms, s.altitude_m, ap);
            dist_step   = s.tas_ms * config->timestep;
            fuel_step   = fuel_flow_kgs(thr, ap) * config->timestep;
            double dlat = seg->lat_target - s.latitude;
            double dlon = seg->lon_target - s.longitude;
            double dist_to_end = sqrt(dlat*dlat + dlon*dlon) * 111000.0;
            if (dist_to_end < dist_step) {
                s.latitude   = seg->lat_target;
                s.longitude  = seg->lon_target;
                current_seg_idx++;
            }
            break;
        }

        /* Descend */
        case 2: {
            s.ias_knots    = seg->speed;
            s.tas_ms       = ias_to_tas(s.ias_knots, s.altitude_m);
            dh_dt          = -10.0;
            double rho     = isa_density(s.altitude_m);
            double cl      = 2.0 * (ap->empty_weight + ap->payload + s.remaining_fuel_kg)
                             * G / (rho * s.tas_ms * s.tas_ms * ap->wing_area);
            double cd      = CD0 + cl*cl / (M_PI * ap->aspect_ratio * ap->oswald_e);
            double drag    = 0.5 * rho * s.tas_ms * s.tas_ms * ap->wing_area * cd;
            double horiz_v = sqrt(fmax(0.0, s.tas_ms*s.tas_ms - dh_dt*dh_dt));
            dist_step      = horiz_v * config->timestep;
            fuel_step      = fuel_flow_kgs(drag * 0.05, ap) * config->timestep;
            s.altitude_m  += dh_dt * config->timestep;
            if (s.altitude_m <= seg->alt_target) {
                s.altitude_m = seg->alt_target;
                current_seg_idx++;
            }
            break;
        }

        default:
            current_seg_idx = plan->num_segments;
            break;
        }

        /* US110 — aplicar componente de vento ao dist_step (ground speed)
         *
         * O vento do segmento atual é lido do shm->current_wind[idx],
         * que a thread ambiente actualizou antes de sem_go ser posted.
         *
         * bearing_flight : ângulo da direcção de voo (rad, 0=N, sentido horário)
         * bearing_wind   : direcção DE ONDE sopra o vento, convertida para
         *                  direcção PARA ONDE vai (+ 180°) para projectar
         *                  no vector de voo.
         * wind_component : positivo = vento de cauda (aumenta dist_step)
         *                  negativo = vento de proa  (diminui dist_step)
         */
        if (shm->wind_ready && dist_step > 0.0) {
            WindData wd = shm->current_wind[idx];
            if (wd.speed_ms > 0.0) {
                /* Bearing do voo: destino relativo à posição actual */
                FlightSegment *cs_wind = &plan->segments[
                    current_seg_idx < plan->num_segments
                    ? current_seg_idx : plan->num_segments - 1];
                double dlat_f = cs_wind->lat_target - s.latitude;
                double dlon_f = cs_wind->lon_target - s.longitude;
                double bear_flight = atan2(dlon_f, dlat_f); /* rad */

                /* Direcção para onde o vento sopra (inverso da origem) */
                double bear_wind = (wd.direction_deg + 180.0) * M_PI / 180.0;

                /* Componente escalar do vento na direcção de voo */
                double wind_component = wd.speed_ms * cos(bear_wind - bear_flight);

                /* Ground speed = TAS + componente de vento; mínimo 1 m/s */
                double gs = s.tas_ms + wind_component;
                if (gs < 1.0) gs = 1.0;

                /* Escalar dist_step pela razão gs/tas */
                if(s.tas_ms > 0)
                    dist_step = dist_step * (gs / s.tas_ms);
            }
        }

        /* Actualizar posição */
        if (current_seg_idx <= plan->num_segments) {
            FlightSegment *cs = &plan->segments[
                current_seg_idx < plan->num_segments
                ? current_seg_idx : plan->num_segments - 1];
            update_position(&s.latitude, &s.longitude,
                            cs->lat_target, cs->lon_target, dist_step);
            s.distance_m += dist_step;
        }

        s.remaining_fuel_kg -= fuel_step;
        if (s.remaining_fuel_kg < 0.0) s.remaining_fuel_kg = 0.0;
        s.timestep_n++;

        /* US105 — escrever no shm e notificar pai */
        shm->flight_status[idx] = s;
        sem_post(&shm->sem_done[idx]);
    }

    /* Update final */
    s.phase = terminate_flag ? -2 : 3;
    shm->flight_status[idx] = s;
    sem_post(&shm->sem_done[idx]);

    /* Filho limpa o seu mapeamento (não faz shm_unlink — é o pai que faz) */
    munmap(shm, sizeof(ShmData));
}

/* ═══════════════════════════════════════════════ DETECÇÃO DE VIOLAÇÕES */

static double haversine_m(double lat1, double lon1,
                           double lat2, double lon2) {
    const double R = 6371000.0;
    double dlat = (lat2 - lat1) * M_PI / 180.0;
    double dlon = (lon2 - lon1) * M_PI / 180.0;
    double a    = sin(dlat/2)*sin(dlat/2)
                + cos(lat1*M_PI/180.0)*cos(lat2*M_PI/180.0)
                  *sin(dlon/2)*sin(dlon/2);
    return 2.0 * R * asin(sqrt(a));
}

static void check_violations(FlightStatus *statuses, pid_t *pids, int n,
                              int *violation_count,
                              FlightStatus history[][MAX_HISTORY_FIXED],
                              int *history_counts,
                              GlobalConfig *config,
                              ViolationEvent *events, int *event_count) {
    static int already_violated[MAX_FLIGHTS][MAX_FLIGHTS]    = {0};
    static int already_warned_future[MAX_FLIGHTS][MAX_FLIGHTS] = {0};

    for (int i = 0; i < n; i++) {
        if (statuses[i].phase >= 3 || statuses[i].phase < 0) continue;
        for (int j = i + 1; j < n; j++) {
            if (statuses[j].phase >= 3 || statuses[j].phase < 0) continue;

            /* Antecipação de proximidade futura (US101) */
            if (history_counts[i] >= 2 && history_counts[j] >= 2) {
                int c_i = history_counts[i];
                int c_j = history_counts[j];

                double lat_diff_i = statuses[i].latitude  - history[i][c_i - 2].latitude;
                double lon_diff_i = statuses[i].longitude - history[i][c_i - 2].longitude;
                double alt_diff_i = statuses[i].altitude_m - history[i][c_i - 2].altitude_m;

                double lat_diff_j = statuses[j].latitude  - history[j][c_j - 2].latitude;
                double lon_diff_j = statuses[j].longitude - history[j][c_j - 2].longitude;
                double alt_diff_j = statuses[j].altitude_m - history[j][c_j - 2].altitude_m;

                double fut_lat_i = statuses[i].latitude  + lat_diff_i * 3.0;
                double fut_lon_i = statuses[i].longitude + lon_diff_i * 3.0;
                double fut_alt_i = statuses[i].altitude_m + alt_diff_i * 3.0;

                double fut_lat_j = statuses[j].latitude  + lat_diff_j * 3.0;
                double fut_lon_j = statuses[j].longitude + lon_diff_j * 3.0;
                double fut_alt_j = statuses[j].altitude_m + alt_diff_j * 3.0;

                double hdist_fut  = haversine_m(fut_lat_i, fut_lon_i, fut_lat_j, fut_lon_j);
                double vdist_fut  = fabs(fut_alt_i - fut_alt_j);
                double dist3d_fut = sqrt(hdist_fut*hdist_fut + vdist_fut*vdist_fut);

                if (dist3d_fut < config->safety_dist && !already_warned_future[i][j]) {
                    already_warned_future[i][j] = 1;
                    printf("[AVISO DE PROXIMIDADE FUTURA] Voos %d e %d a %.0f m "
                           "em 3 passos (projeção linear)\n",
                           statuses[i].flight_id, statuses[j].flight_id, dist3d_fut);
                }
            }

            if (already_violated[i][j]) continue;

            double hdist  = haversine_m(statuses[i].latitude,  statuses[i].longitude,
                                        statuses[j].latitude,  statuses[j].longitude);
            double vdist  = fabs(statuses[i].altitude_m - statuses[j].altitude_m);
            double dist3d = sqrt(hdist*hdist + vdist*vdist);

            if (dist3d < config->safety_dist) {
                already_violated[i][j] = 1;
                (*violation_count)++;
                printf("[VIOLAÇÃO] Voos %d e %d a %.0f m de distância! "
                       "(h=%.0f m, v=%.0f m)\n",
                       statuses[i].flight_id, statuses[j].flight_id,
                       dist3d, hdist, vdist);
                fflush(stdout);
                kill(pids[i], SIGUSR1);
                kill(pids[j], SIGUSR1);

                if (*event_count < MAX_VIOLATION_EVENTS) {
                    ViolationEvent *ev = &events[*event_count];
                    ev->timestep    = statuses[i].timestep_n;
                    ev->timestamp_s = statuses[i].timestep_n * config->timestep;
                    ev->flight_id_a = statuses[i].flight_id;
                    ev->flight_id_b = statuses[j].flight_id;
                    ev->lat_a       = statuses[i].latitude;
                    ev->lon_a       = statuses[i].longitude;
                    ev->alt_a       = statuses[i].altitude_m;
                    ev->tas_a       = statuses[i].tas_ms;
                    ev->lat_b       = statuses[j].latitude;
                    ev->lon_b       = statuses[j].longitude;
                    ev->alt_b       = statuses[j].altitude_m;
                    ev->tas_b       = statuses[j].tas_ms;
                    ev->dist3d_m    = dist3d;
                    (*event_count)++;

                    /* US107 — notificar thread_report via pending_event */
                    pthread_mutex_lock(&g_thread_mutex);

                    g_shared.pending_event = *ev;
                    g_shared.violation_available = 1;

                    pthread_cond_signal(&g_cond_report);

                    pthread_mutex_unlock(&g_thread_mutex);
                }
            }
        }
    }
}

/* ═══════════════════════════════════════════════════════ RELATÓRIO */

static void generate_report(FlightStatus *final_status, int n,
                             int violation_count, ViolationEvent *events,
                             int event_count, double timestep,
                             const char *report_date, const char *report_area) {
    char fname[256];
    if (strcmp(report_date, "UNKNOWN") != 0 && strcmp(report_area, "UNKNOWN") != 0 && n > 0) {
        sprintf(fname, "simulation_report_%s_%s_%d.txt", report_date, report_area, final_status[0].flight_id);
    } else {
        sprintf(fname, "simulation_report.txt");
    }
    FILE *f = fopen(fname, "w");
    if (!f) { perror("Erro ao criar relatório"); return; }

    fprintf(f, "==========================================================\n");
    fprintf(f, " RELATÓRIO DE SIMULAÇÃO — AISafe Flight Simulator\n");
    fprintf(f, "==========================================================\n");
    fprintf(f, " Voos simulados: %d\n", n);
    fprintf(f, " Timestep       : %.0f s\n", timestep);
    fprintf(f, " Violações     : %d\n", violation_count);
    fprintf(f, "----------------------------------------------------------\n");

    int all_ok = 1;
    for (int i = 0; i < n; i++) {
        const char *estado =
            (final_status[i].phase == 3) ? "CONCLUÍDO" : "ABORTADO";
        if (final_status[i].phase != 3) all_ok = 0;
        fprintf(f, " Voo %d | Estado: %-10s | Combustível restante: %.1f kg\n",
                final_status[i].flight_id, estado, final_status[i].remaining_fuel_kg);
        fprintf(f, "        | Tempo simulado: %.0f s (%.1f min)\n",
                final_status[i].timestep_n * timestep,
                final_status[i].timestep_n * timestep / 60.0);
        fprintf(f, "        | Posição final: (%.4f°, %.4f°) | Alt: %.0f m\n",
                final_status[i].latitude, final_status[i].longitude,
                final_status[i].altitude_m);
        fprintf(f, "        | Passos: %d | Distância: %.0f km\n",
                final_status[i].timestep_n,
                final_status[i].distance_m / 1000.0);
    }
    fprintf(f, "----------------------------------------------------------\n");

    if (event_count > 0) {
        fprintf(f, "----------------------------------------------------------\n");
        fprintf(f, " EVENTOS DE VIOLAÇÃO DE SEGURANÇA\n");
        fprintf(f, "----------------------------------------------------------\n");
        for (int i = 0; i < event_count; i++) {
            ViolationEvent *ev = &events[i];
            fprintf(f, " [%d] T+%.0fs (passo %d) | Voos %d e %d | Dist: %.0f m\n",
                    i + 1, ev->timestamp_s, ev->timestep,
                    ev->flight_id_a, ev->flight_id_b, ev->dist3d_m);
            fprintf(f, "      Voo %d | Pos: (%.4f°, %.4f°) | Alt: %.0f m | Vel: %.1f m/s\n",
                    ev->flight_id_a, ev->lat_a, ev->lon_a, ev->alt_a, ev->tas_a);
            fprintf(f, "      Voo %d | Pos: (%.4f°, %.4f°) | Alt: %.0f m | Vel: %.1f m/s\n",
                    ev->flight_id_b, ev->lat_b, ev->lon_b, ev->alt_b, ev->tas_b);
        }
    }
    fprintf(f, " Resultado: %s\n",
            (all_ok && violation_count == 0) ? "APROVADO"
          : (all_ok)                         ? "APROVADO COM AVISOS"
          :                                    "REPROVADO");
    fprintf(f, "==========================================================\n");
    fclose(f);
    printf("\n[Simulador] Relatório guardado em '%s'\n", fname);
}

/* ═══════════════════════════════ US110 — THREAD DE AMBIENTE */

/*
 * thread_env_fn — thread ambiente do processo pai.
 *
 * Responsabilidade:
 *   1. Na primeira iteração (arranque), carrega o vento inicial de cada voo
 *      a partir do segmento activo (índice 0) e escreve em shm->current_wind[].
 *      Marca shm->wind_ready = 1 para que os filhos saibam que o vento está
 *      disponível.
 *   2. A cada time step subsequente:
 *      - Aguarda sem_env (posted pelo main loop antes de sem_go[i]).
 *      - Percorre todos os voos activos e actualiza current_wind[i] com o
 *        vento do segmento que a FlightStatus indica estar activo (fase).
 *        Como os filhos ainda não avançaram (sem_go ainda não foi postado),
 *        a leitura de flight_status[i].timestep_n é segura.
 *      - Faz sem_post(sem_env_done) para o main loop saber que o vento
 *        foi escrito e que pode avançar os filhos.
 *
 * Sincronização:
 *   Main loop:           sem_post(sem_env)  →  sem_wait(sem_env_done)
 *   Thread ambiente:     sem_wait(sem_env)  →  [escreve vento]  →  sem_post(sem_env_done)
 *
 * Conversão de unidades:
 *   O CSV exporta wind_speed_knots; a física usa m/s.
 *   1 knot = 0.51444 m/s  (constante KNOT já definida).
 */
static void *thread_env_fn(void *arg) {
    (void)arg;

    ShmData    *shm        = g_shared.shm;
    FlightPlan *plans      = g_shared.plans;
    int         n          = g_shared.num_flights_env;

    /* ── Carga inicial: usa o segmento 0 de cada plano ── */
    for (int i = 0; i < n; i++) {
        if (plans[i].num_segments > 0) {
            FlightSegment *seg        = &plans[i].segments[0];
            shm->current_wind[i].direction_deg = seg->wind_dir_deg;
            shm->current_wind[i].speed_ms      = seg->wind_speed_knots * KNOT;
        } else {
            shm->current_wind[i].direction_deg = 0.0;
            shm->current_wind[i].speed_ms      = 0.0;
        }
    }
    shm->wind_ready = 1;
    printf("[US110] Thread ambiente: vento inicial carregado para %d voos.\n", n);
    fflush(stdout);

    /* ── Loop passo a passo ── */
    while (1) {
        /* Aguardar autorização do main loop para avançar um passo */
        while (sem_wait(&shm->sem_env) == -1) {
            if (!g_running) goto env_done;
        }
        if (!g_running) break;

        /* Verificar flag de fim de simulação */
        if (g_shared.sim_done) break;

        /*
         * Actualizar vento para cada voo activo.
         * Usa o timestep_n actual para determinar qual o segmento activo:
         * a fase (phase) do FlightStatus indica o índice lógico do segmento.
         * Como o CSV tem um registo por segmento, usamos a fase como proxy
         * de índice de segmento (0=climb, 1=cruise, 2=descend).
         * Se o plano tiver mais segmentos do mesmo tipo, a correspondência
         * é aproximada — suficiente para o efeito de vento simulado.
         */
        for (int i = 0; i < n; i++) {
            if (shm->flight_done[i]) continue;

            int phase = shm->flight_status[i].phase;
            /* Mapear fase para índice de segmento do plano */
            int seg_idx = (phase >= 0 && phase < plans[i].num_segments)
                          ? phase : plans[i].num_segments - 1;
            if (seg_idx < 0) seg_idx = 0;

            FlightSegment *seg = &plans[i].segments[seg_idx];
            shm->current_wind[i].direction_deg = seg->wind_dir_deg;
            shm->current_wind[i].speed_ms      = seg->wind_speed_knots * KNOT;
        }

        /* Notificar main loop que o vento foi actualizado */
        sem_post(&shm->sem_env_done);
    }

env_done:
    printf("[US110] Thread ambiente terminada.\n");
    fflush(stdout);
    return NULL;
}

/* ═══════════════════════════════ US106 — THREAD DE DETEÇÃO */

static void *thread_detection_fn(void *arg)
{
    (void)arg;

    pthread_mutex_lock(&g_thread_mutex);

    while (!g_shared.sim_done)
    {
        while (!g_shared.detection_requested &&
               !g_shared.sim_done)
        {
            pthread_cond_wait(
                &g_cond_detection,
                &g_thread_mutex
            );
        }

        if (g_shared.sim_done)
            break;

        g_shared.detection_requested = 0;

        pthread_mutex_unlock(&g_thread_mutex);

        check_violations(
            g_shared.current,
            g_shared.pids,
            g_shared.num_flights,
            g_shared.violation_count,
            g_shared.history,
            g_shared.history_counts,
            g_shared.config,
            g_shared.events,
            g_shared.event_count
        );

        pthread_mutex_lock(&g_thread_mutex);
    }

    pthread_mutex_unlock(&g_thread_mutex);
    return NULL;
}

/* ═══════════════════════════════ US106/107 — THREAD DE RELATÓRIO */

static void *thread_report_fn(void *arg)
{
    (void)arg;

    pthread_mutex_lock(&g_thread_mutex);

    while (!g_shared.sim_done)
    {
        while (!g_shared.violation_available &&
               !g_shared.sim_done)
        {
            pthread_cond_wait(
                &g_cond_report,
                &g_thread_mutex
            );
        }

        if (g_shared.sim_done)
            break;

        ViolationEvent ev = g_shared.pending_event;

        g_shared.violation_available = 0;

        pthread_mutex_unlock(&g_thread_mutex);

        printf(
            "[THREAD RELATÓRIO] Violação registada: "
            "Voos %d e %d a T+%.0fs (dist=%.0fm)\n",
            ev.flight_id_a,
            ev.flight_id_b,
            ev.timestamp_s,
            ev.dist3d_m
        );

        fflush(stdout);

        pthread_mutex_lock(&g_thread_mutex);
    }

    pthread_mutex_unlock(&g_thread_mutex);
    return NULL;
}

/* Helpers para coordenar o main com as threads */
static void trigger_detection(void)
{
    pthread_mutex_lock(&g_thread_mutex);

    g_shared.detection_requested = 1;

    pthread_cond_signal(&g_cond_detection);

    pthread_mutex_unlock(&g_thread_mutex);
}

static void signal_sim_done(void)
{
    pthread_mutex_lock(&g_thread_mutex);

    g_shared.sim_done = 1;

    pthread_cond_broadcast(&g_cond_detection);
    pthread_cond_broadcast(&g_cond_report);

    pthread_mutex_unlock(&g_thread_mutex);
}

/* ═══════════════════════════════════════════════════════════ MAIN */

int main(int argc, char *argv[]) {
    GlobalConfig config = {60.0, 500.0, 3, MAX_HISTORY_FIXED};
    const char *csv_file = NULL;

    time_t t = time(NULL);
    struct tm tm_info = *localtime(&t);
    char report_date[32];
    snprintf(report_date, sizeof(report_date), "%04d-%02d", tm_info.tm_year + 1900, tm_info.tm_mon + 1);
    
    char report_area[32] = "UNKNOWN";

    for (int i = 1; i < argc; i++) {
        if      (strcmp(argv[i], "--timestep")      == 0 && i + 1 < argc) config.timestep       = atof(argv[++i]);
        else if (strcmp(argv[i], "--safety-dist")   == 0 && i + 1 < argc) config.safety_dist    = atof(argv[++i]);
        else if (strcmp(argv[i], "--max-violations")== 0 && i + 1 < argc) config.max_violations = atoi(argv[++i]);
        else if (strcmp(argv[i], "--max-history")   == 0 && i + 1 < argc) config.max_history    = atoi(argv[++i]);
        else if (strcmp(argv[i], "--report-area")   == 0 && i + 1 < argc) strncpy(report_area, argv[++i], 31);
        else if (csv_file == NULL) csv_file = argv[i];
    }

    if (csv_file == NULL) {
        fprintf(stderr,
                "Erro: Caminho do ficheiro CSV não fornecido.\n"
                "Uso: %s [opções] <ficheiro.csv>\n"
                "  --timestep <s>         (default: 60)\n"
                "  --safety-dist <m>      (default: 500)\n"
                "  --max-violations <n>   (default: 3)\n"
                "  --max-history <steps>  (ignorado; fixo em %d)\n",
                argv[0], MAX_HISTORY_FIXED);
        exit(EXIT_FAILURE);
    }

    FlightPlan plans[MAX_FLIGHTS];
    int num_flights = 0;

    if (load_flights_from_csv(csv_file, plans, &num_flights) < 0)
        exit(EXIT_FAILURE);
    if (num_flights == 0) {
        fprintf(stderr, "Erro: Nenhum plano de voo válido em '%s'.\n", csv_file);
        exit(EXIT_FAILURE);
    }

    /* ── US105 — Criar/mapear o segmento de memória partilhada ───── */
    shm_unlink(SHM_NAME);   /* limpar eventual lixo de execução anterior */

    int shm_fd = shm_open(SHM_NAME, O_CREAT | O_RDWR, 0666);
    if (shm_fd < 0) { perror("shm_open"); exit(EXIT_FAILURE); }

    if (ftruncate(shm_fd, sizeof(ShmData)) < 0) {
        perror("ftruncate"); exit(EXIT_FAILURE);
    }

    ShmData *shm = mmap(NULL, sizeof(ShmData),
                        PROT_READ | PROT_WRITE, MAP_SHARED, shm_fd, 0);
    if (shm == MAP_FAILED) { perror("mmap"); exit(EXIT_FAILURE); }

    /* Guardar globais para cleanup em SIGINT */
    g_shm    = shm;
    g_shm_fd = shm_fd;

    /* Zerar e inicializar semáforos pshared (pshared=1 → visíveis entre processos) */
    memset(shm, 0, sizeof(ShmData));
    for (int i = 0; i < num_flights; i++) {
        if (sem_init(&shm->sem_go[i],   1, 0) < 0) { perror("sem_init go");   exit(EXIT_FAILURE); }
        if (sem_init(&shm->sem_done[i], 1, 0) < 0) { perror("sem_init done"); exit(EXIT_FAILURE); }
    }
    /* US110 — semáforos da thread ambiente (valor inicial 0 — bloqueada até main post) */
    if (sem_init(&shm->sem_env,      1, 0) < 0) { perror("sem_init env");      exit(EXIT_FAILURE); }
    if (sem_init(&shm->sem_env_done, 1, 0) < 0) { perror("sem_init env_done"); exit(EXIT_FAILURE); }

    printf("[US105] Segmento SHM '%s' alocado (%.1f MB)\n",
           SHM_NAME, (double)sizeof(ShmData) / (1024*1024));

    /* Registar sinais do pai */
    struct sigaction sa_int, sa_usr1;
    memset(&sa_int,  0, sizeof(sa_int));
    memset(&sa_usr1, 0, sizeof(sa_usr1));
    sa_int.sa_handler  = handle_sigint_parent;
    sa_usr1.sa_handler = handle_sigusr1;
    sa_int.sa_flags    = SA_RESTART;
    sa_usr1.sa_flags   = SA_RESTART;
    sigaction(SIGINT,  &sa_int,  NULL);
    sigaction(SIGUSR1, &sa_usr1, NULL);
    signal(SIGPIPE, SIG_IGN);

    pid_t pids[MAX_FLIGHTS];
    FlightStatus final_status[MAX_FLIGHTS];
    memset(final_status, 0, sizeof(final_status));

    for (int i = 0; i < num_flights; i++) {
        shm->flight_status[i].flight_id = plans[i].flight_id;
        shm->flight_status[i].phase     = -1;
        final_status[i].flight_id       = plans[i].flight_id;
        final_status[i].phase           = -1;
    }

    /* Preencher g_shared — threads do pai apontam para dentro do shm */
    memset(&g_shared, 0, sizeof(g_shared));
    g_shared.current         = shm->flight_status;
    g_shared.pids            = pids;
    g_shared.num_flights     = num_flights;
    g_shared.history         = shm->history;
    g_shared.history_counts  = shm->history_counts;
    g_shared.config          = &config;
    g_shared.events          = shm->events;
    g_shared.event_count     = &shm->event_count;
    g_shared.violation_count = &shm->violation_count;
    g_shared.sim_done        = 0;
    g_shared.detection_requested = 0;
    g_shared.violation_available = 0;
    /* US110 — ponteiros para a thread ambiente */
    g_shared.shm             = shm;
    g_shared.plans           = plans;
    g_shared.num_flights_env = num_flights;

    /* ── US110 — Lançar thread ambiente ANTES das outras threads e forks ── */
    pthread_t tid_env;
    if (pthread_create(&tid_env, NULL, thread_env_fn, NULL) != 0) {
        perror("pthread_create env"); exit(EXIT_FAILURE);
    }
    printf("[US110] Thread ambiente iniciada.\n");

    /* ── US106 — Lançar threads ANTES dos forks ── */
    pthread_t tid_detection, tid_report;
    if (pthread_create(&tid_detection, NULL, thread_detection_fn, NULL) != 0) {
        perror("pthread_create detection"); exit(EXIT_FAILURE);
    }
    if (pthread_create(&tid_report, NULL, thread_report_fn, NULL) != 0) {
        perror("pthread_create report"); exit(EXIT_FAILURE);
    }
    printf("[Simulador] Threads de deteção e relatório iniciadas.\n\n");

    printf("╔══════════════════════════════════════════════════════════╗\n");
    printf("║  AISafe Flight Simulator — Sprint 3 US105/106/107/110   ║\n");
    printf("║      A ler dados de: %-33s ║\n", csv_file);
    printf("║      Voos a simular: %-33d ║\n", num_flights);
    printf("╚══════════════════════════════════════════════════════════╝\n\n");
    fflush(stdout);

    /* ── US105 — Fork: filho mapeia o mesmo shm ── */
    for (int i = 0; i < num_flights; i++) {
        pids[i] = fork();
        if (pids[i] < 0) { perror("fork"); exit(EXIT_FAILURE); }

        if (pids[i] == 0) {
            /*
             * Filho: o fd shm_fd é herdado.
             * O mapeamento mmap MAP_SHARED também é herdado — o filho
             * usa o mesmo ponteiro shm. Fechar o fd não destrói o mapeamento.
             */
            close(shm_fd);  /* fd não precisa ficar aberto após mmap */
            execute_flight(&plans[i], shm, i, &config);
            exit(EXIT_SUCCESS);
        }

        printf("[Simulador] Voo %d iniciado (PID %d, slot %d)\n",
               plans[i].flight_id, pids[i], i);
    }
    printf("\n");

    int finished     = 0;
    int violation_ct = 0;

    while (g_running && finished < num_flights) {

        /* --- Fase 0: US110 — actualizar vento antes de autorizar filhos ---
         *
         * A thread ambiente aguarda sem_env; ao receber, calcula o vento
         * para o passo actual e faz post(sem_env_done).
         * Só depois postamos sem_go[i], garantindo que o filho lê o vento
         * correcto quando começa a calcular o passo.
         */
        sem_post(&shm->sem_env);
        while (sem_wait(&shm->sem_env_done) == -1) {
            if (!g_running) break;
        }

        /* --- Fase 1: autorizar todos os filhos ainda activos (US108) --- */
        for (int i = 0; i < num_flights; i++) {
            if (shm->flight_done[i]) continue;
            sem_post(&shm->sem_go[i]);
        }

        /* --- Fase 2: aguardar que cada filho escreva o seu passo --- */
        for (int i = 0; i < num_flights; i++) {
            if (shm->flight_done[i]) continue;

            /* sem_done bloqueia até o filho ter escrito flight_status[i] */
            while (sem_wait(&shm->sem_done[i]) == -1) {
                if (!g_running) break;
            }
            if (!g_running) break;

            FlightStatus s = shm->flight_status[i];

            /* Guardar no histórico */
            if (shm->history_counts[i] < MAX_HISTORY_FIXED) {
                shm->history[i][shm->history_counts[i]] = s;
                shm->history_counts[i]++;
            }

            const char *fase[] = {"SUBIDA","CRUZEIRO","DESCIDA","FIM"};
            printf("[Voo %d | passo %3d | %s] "
                   "Pos(%.3f°,%.3f°) Alt=%.0fm "
                   "IAS=%.0fkt TAS=%.0fm/s Fuel=%.0fkg\n",
                   s.flight_id, s.timestep_n,
                   (s.phase >= 0 && s.phase <= 3) ? fase[s.phase] : "?",
                   s.latitude, s.longitude, s.altitude_m,
                   s.ias_knots, s.tas_ms, s.remaining_fuel_kg);
            fflush(stdout);

            if (s.phase == 3 || s.phase == -2) {
                final_status[i]       = s;
                shm->flight_done[i]   = 1;
                finished++;

                if (s.phase == 3)
                    printf("[Voo %d]  Chegou ao destino. "
                           "Combustível restante: %.1f kg\n\n",
                           s.flight_id, s.remaining_fuel_kg);
                else
                    printf("[Voo %d] ⚠ Voo abortado de emergência.\n\n",
                           s.flight_id);
            }
        }
        if (!g_running) break;

        /* --- Fase 3: deteção de violações via thread_detection (US106) --- */
        trigger_detection();
        violation_ct = shm->violation_count;

        /* --- Fase 4: terminação antecipada --- */
        if (violation_ct >= config.max_violations) {
            printf("\n[SISTEMA] LIMITE DE VIOLAÇÕES EXCEDIDO (%d)! "
                   "A abortar simulação...\n", config.max_violations);

            /* Desbloquear filhos e enviar SIGTERM */
            for (int k = 0; k < num_flights; k++) {
                if (!shm->flight_done[k]) {
                    sem_post(&shm->sem_go[k]);
                    kill(pids[k], SIGTERM);
                }
            }
            /* Drenar sem_done para não deixar filhos bloqueados no post */
            for (int k = 0; k < num_flights; k++) {
                if (!shm->flight_done[k]) {
                    /* Filho pode ou não ter feito post; tentativa não-bloqueante */
                    sem_trywait(&shm->sem_done[k]);
                    shm->flight_done[k] = 1;
                    finished++;
                }
            }
            break;
        }
    }

    printf("\n[Simulador] A encerrar simulação...\n");

    if (!g_running) {
        for (int i = 0; i < num_flights; i++) {
            if (!shm->flight_done[i]) {
                kill(pids[i], SIGTERM);
                sem_post(&shm->sem_go[i]);
                sem_trywait(&shm->sem_done[i]);
            }
        }
    }

    for (int i = 0; i < num_flights; i++) {
        int wstatus;
        waitpid(pids[i], &wstatus, 0);
        if (WIFEXITED(wstatus))
            printf("[Simulador] Voo %d (PID %d) terminou com código %d.\n",
                   plans[i].flight_id, pids[i], WEXITSTATUS(wstatus));
        if (final_status[i].phase == -1)
            final_status[i] = shm->flight_status[i];
    }

    /* ── US110 — Terminar thread ambiente ──
     * sim_done já foi marcado por signal_sim_done().
     * Fazemos um post final em sem_env para desbloquear a thread
     * caso esteja à espera, e depois join.
     */
    signal_sim_done();
    sem_post(&shm->sem_env);          /* desbloquear thread ambiente */
    pthread_join(tid_env,       NULL);
    /* ── US106 — Terminar threads de deteção e relatório ── */
    pthread_join(tid_detection, NULL);
    pthread_join(tid_report,    NULL);
    printf("[Simulador] Threads terminadas.\n");

    int final_violation_count = shm->violation_count;
    int final_event_count     = shm->event_count;

    /* Copiar eventos do shm para stack antes do munmap */
    ViolationEvent events_copy[MAX_VIOLATION_EVENTS];
    memcpy(events_copy, shm->events,
           final_event_count * sizeof(ViolationEvent));

    generate_report(final_status, num_flights, final_violation_count,
                    events_copy, final_event_count, config.timestep, report_date, report_area);

    /* ── US105/110 — Destruir semáforos e libertar shm ── */
    for (int i = 0; i < num_flights; i++) {
        sem_destroy(&shm->sem_go[i]);
        sem_destroy(&shm->sem_done[i]);
    }
    sem_destroy(&shm->sem_env);
    sem_destroy(&shm->sem_env_done);
    munmap(shm,  sizeof(ShmData));
    close(shm_fd);
    shm_unlink(SHM_NAME);

    printf("[Simulador] Memória partilhada libertada.\n");
    printf("[Simulador] Simulação concluída. Violações detectadas: %d\n",
           final_violation_count);
    return 0;
}