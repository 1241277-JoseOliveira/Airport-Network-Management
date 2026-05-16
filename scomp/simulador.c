/*
 * simulador.c
 *
 * - Simulador_v1.xlsx: define as constantes físicas (ISA, TSFC, Thrust, Wing area,
 * pesos, timestep) e as fórmulas usadas por coluna:
 * densidade do ar, TAS, Lift, Drag, dW/dt, distância, altitude.
 *
 * SCOMP:
 * - Processo pai   : lê posições via pipes, detecção de violações, relatório.
 * - Processo filho : simula a física de um voo, envia FlightStatus pelo pipe.
 * - Sinais         : SIGINT → paragem ordenada; SIGUSR1 → violação de proximidade.
 * - select()       : leitura não-bloqueante dos pipes (sincronização).
 *
 * Correções aplicadas (Maio 2026):
 * FIX-1 [US102] violation_count agora conta corretamente colisões persistentes
 * (memset removido do check_violations).
 * FIX-2 [US100] Código morto g_violation no filho removido.
 * FIX-3 [US100] update_position corrigida para aplicar cos(lat) à longitude.
 * FIX-4 [US100] Leitura do update final (phase=3) protegida com loop de leitura
 * exaustivo dentro do select (drena todos os FlightStatus pendentes).
 * FIX-5 [US101] Histórico de posições implementado no processo pai.
 * FIX-6 [Integração] Combustível planeado lido a partir da nova coluna do CSV.
 *
 * US103 — Sincronização por passo de tempo:
 * Implementada com um pipe de "ACK" por filho:
 * - O pai envia um byte de "go" (TOKEN) ao filho no início de cada passo.
 * - O filho só avança quando recebe esse token (read bloqueante no pipe ctl).
 * - O filho escreve o FlightStatus e depois espera pelo próximo token.
 * - O pai só avança para o passo seguinte depois de ter lido o FlightStatus
 * de TODOS os filhos activos — garantindo lockstep determinista.
 *
 * Compilação: gcc -Wall -Wextra -o simulador simulador.c -lm
 */

#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <sys/select.h>
#include <signal.h>
#include <string.h>
#include <math.h>
#include <fcntl.h>
#include <time.h>
#include <strings.h>

/* ────────────────────────────────────────────────────────── ESTRUTURAS */

#define MAX_FLIGHTS   100
#define MAX_SEGMENTS   20

/* US102 */
#define MAX_VIOLATIONS  3
volatile sig_atomic_t terminate_flag = 0;

/* US103 — token enviado pelo pai para autorizar cada passo */
#define STEP_TOKEN  ((char)0x01)

typedef struct {
    double timestep;
    double safety_dist;
    int    max_violations;
    int    max_history;
} GlobalConfig;
/* US109 — Registo de cada evento de violação para o relatório */
#define MAX_VIOLATION_EVENTS 1000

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
    char   type[32];      /* "Climb", "Cruise", "Descend" */
    double lat_init;
    double lon_init;
    double alt_init;
    double speed;         /* IAS (knots) */
    double lat_target;
    double lon_target;
    double alt_target;
} FlightSegment;

typedef struct {
    int            flight_id;
    double         initial_fuel; /* FIX-6: Combustível inicial lido do CSV */
    AircraftParams aircraft_params;
    int            num_segments;
    FlightSegment  segments[MAX_SEGMENTS];
} FlightPlan;

/* ────────────────────────────────────────────────── CONSTANTES FÍSICAS */

/* ISA */
#define T0          288.2     /* K   */
#define LAMBDA      -0.0065   /* K/m */
#define RHO0          1.2250  /* kg/m³ */
#define P0        101325.0    /* Pa  */
#define R_GAS       287.0     /* J/(kg·K) */
#define GAMMA         1.4
#define G             9.81    /* m/s² */
#define KNOT          0.51444 /* m/s por nó */

#define CD0             0.02
#define THRUST_V_REF    0.9   /* Mach */
#define TROPOPAUSE   11000.0

/* ─────────────────────────────────────── ESTRUTURA PARTILHADA VIA PIPE */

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

/* ──────────────────────────────────────────────────────────── SINAIS */

volatile sig_atomic_t g_running  = 1;
volatile sig_atomic_t g_violation = 0;

static void handle_sigint(int sig)  { (void)sig; g_running = 0; }
static void handle_sigusr1(int sig) { (void)sig; g_violation = 1; }

/* Handlers específicos do filho */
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

/* ───────────────────────────────────────────── PARSING DO FICHEIRO CSV */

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

        int parsed = sscanf(line,
                   "%d,%31[^,],%lf,%lf,%lf,%lf,%lf,%lf,%lf,%lf,%lf,%lf,%lf,%lf,%lf,%d,%lf,%lf,%lf",
                   &flight_id, type,
                   &lat_init, &lon_init, &alt_init,
                   &speed,
                   &lat_target, &lon_target, &alt_target, &fuel_planeado,
                   &ap.wing_area, &ap.aspect_ratio, &ap.oswald_e,
                   &ap.empty_weight, &ap.payload, &ap.num_engines,
                   &ap.tsfc, &ap.thrust_v0, &ap.thrust_vmax);

        /* FIX-6: O sscanf agora lê o combustível como o 10º parâmetro */
        if (parsed < 10)
            continue;

        int plan_idx = -1;
        for (int i = 0; i < *num_flights; i++) {
            if (plans[i].flight_id == flight_id) { plan_idx = i; break; }
        }
        if (plan_idx == -1) {
            if (*num_flights >= MAX_FLIGHTS) {
                fprintf(stderr,
                        "Aviso: Limite máximo de %d voos atingido.\n",
                        MAX_FLIGHTS);
                break;
            }
            plan_idx = *num_flights;
            plans[plan_idx].flight_id   = flight_id;
            plans[plan_idx].num_segments = 0;
            (*num_flights)++;
        }

        /* FIX-6: Guarda o combustível e config física na primeira fase */
        if (plans[plan_idx].num_segments == 0) {
            plans[plan_idx].initial_fuel = fuel_planeado;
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
            seg->lat_target = lat_target;
            seg->lon_target = lon_target;
            seg->alt_target = alt_target;
            plans[plan_idx].num_segments++;
        }
    }

    fclose(file);
    return 0;
}

/* ──────────────────────────────────────── FUNÇÕES FÍSICAS (ISA + voo) */

static double isa_temperature(double alt_m) {
    return (alt_m >= TROPOPAUSE) ? 216.7 : T0 + LAMBDA * alt_m;
}

static double isa_density(double alt_m) {
    if (alt_m < TROPOPAUSE) {
        double T   = isa_temperature(alt_m);
        double exp_val = G / (-LAMBDA * R_GAS) - 1.0;
        return RHO0 * pow(T / T0, exp_val);
    }
    double T_trop  = isa_temperature(TROPOPAUSE);
    double exp_val = G / (-LAMBDA * R_GAS) - 1.0;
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

/*
 * FIX-3 — update_position corrigida:
 * A versão original não aplicava cos(lat) à componente longitudinal,
 * causando erro geodésico crescente. Corrigido.
 */
static void update_position(double *lat, double *lon,
                             double dest_lat, double dest_lon,
                             double dist_m) {
    const double R = 6371000.0;
    double dlat    = (dest_lat - *lat) * M_PI / 180.0;
    double dlon    = (dest_lon - *lon) * M_PI / 180.0;
    double bearing = atan2(dlon, dlat);
    double d_rad   = dist_m / R;

    *lat += (d_rad * cos(bearing)) * (180.0 / M_PI);
    /* FIX-3: divisão por cos(lat) para corrigir componente longitudinal */
    double cos_lat = cos((*lat) * M_PI / 180.0);
    if (fabs(cos_lat) > 1e-9)
        *lon += (d_rad * sin(bearing)) * (180.0 / M_PI) / cos_lat;
}

/* ──────────────────────────────── PROCESSO FILHO — executa um voo
 *
 * US103: o filho recebe um pipe de controlo (ctl_fd) adicional.
 * Antes de calcular cada passo, faz read(ctl_fd, &tok, 1) — bloqueante.
 * O pai só envia o token quando estiver pronto para receber o próximo passo.
 * Assim a progressão é estritamente sincronizada passo a passo.
 */
static void execute_flight(FlightPlan *plan, int write_fd, int ctl_fd, GlobalConfig *config) {
    /* --- Configurar sinais do filho --- */
    struct sigaction sa_int, sa_usr1, sa_term;
    memset(&sa_int,  0, sizeof(sa_int));
    memset(&sa_usr1, 0, sizeof(sa_usr1));
    memset(&sa_term, 0, sizeof(sa_term));

    sa_int.sa_handler  = handle_sigint;
    sa_int.sa_flags    = SA_RESTART;

    sa_usr1.sa_handler = handle_violation_child;
    sa_usr1.sa_flags   = SA_RESTART;
    sigfillset(&sa_usr1.sa_mask); /* bloqueia todos durante SIGUSR1 */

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

    if (plan->num_segments > 0) {
        s.latitude   = plan->segments[0].lat_init;
        s.longitude  = plan->segments[0].lon_init;
        s.altitude_m = plan->segments[0].alt_init;
        s.ias_knots  = plan->segments[0].speed;
    } else {
        const char msg[] = "\n[VOO] Erro: Plano de voo sem segmentos.\n";
        write(STDOUT_FILENO, msg, sizeof(msg) - 1);
        s.phase = -2;
        write(write_fd, &s, sizeof(FlightStatus));
        close(write_fd);
        close(ctl_fd);
        exit(EXIT_FAILURE);
    }
    s.tas_ms            = ias_to_tas(s.ias_knots, s.altitude_m);

    /* FIX-6: Usar o combustível proveniente do ficheiro CSV */
    s.remaining_fuel_kg = plan->initial_fuel;

    s.distance_m        = 0.0;
    s.timestep_n        = 0;

    int current_seg_idx = 0;
    AircraftParams *ap = &plan->aircraft_params;

    /* ─── LOOP PRINCIPAL ─────────────────────────────────────────── */
    while (g_running && !terminate_flag &&
           s.remaining_fuel_kg > 0.0 &&
           current_seg_idx < plan->num_segments) {

        /*
         * US103 — aguardar token de autorização do pai antes de avançar.
         * FIX-2 — código morto (g_violation no filho) eliminado aqui.
         */
        char tok = 0;
        ssize_t nr = read(ctl_fd, &tok, 1);
        if (nr <= 0 || tok != STEP_TOKEN) {
            /* pai fechou o pipe de controlo (terminação) */
            break;
        }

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

        /*
         * FIX-4 — O filho escreve o FlightStatus de imediato (sem sleep).
         * A sincronização agora é feita pelo token no início do próximo ciclo,
         * não por sleep(1) (que era não-determinista).
         */
        ssize_t written = write(write_fd, &s, sizeof(FlightStatus));
        if (written < 0) { perror("Filho: erro ao escrever no pipe"); break; }
    }

    /* Update final */
    s.phase = terminate_flag ? -2 : 3;
    write(write_fd, &s, sizeof(FlightStatus));
    close(write_fd);
    close(ctl_fd);
}

/* ────────────────────────────────────── DETECÇÃO DE VIOLAÇÕES */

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

/*
 * FIX-1 [US102] — check_violations modificado:
 * O memset() foi removido para garantir que a matriz de colisões mantém
 * a memória das violações passadas ao longo de toda a simulação, impedindo
 * que múltiplos relatórios sejam gerados para o mesmo par no mesmo instante.
 */
static void check_violations(FlightStatus *statuses, pid_t *pids, int n,
                              int *violation_count,
                              FlightStatus **history, int *history_counts,
                              GlobalConfig *config,ViolationEvent *events, int *event_count) {
    /* Matriz de pares já notificados */
    static int already_violated[MAX_FLIGHTS][MAX_FLIGHTS] = {0};
    static int already_warned_future[MAX_FLIGHTS][MAX_FLIGHTS] = {0};

    for (int i = 0; i < n; i++) {
        if (statuses[i].phase >= 3 || statuses[i].phase < 0) continue;
        for (int j = i + 1; j < n; j++) {
            if (statuses[j].phase >= 3 || statuses[j].phase < 0) continue;

            /* BUG-1 [US101] — Antecipação de proximidade futura */
            if (history_counts[i] >= 2 && history_counts[j] >= 2) {
                int c_i = history_counts[i];
                int c_j = history_counts[j];

                double lat_diff_i = statuses[i].latitude - history[i][c_i - 2].latitude;
                double lon_diff_i = statuses[i].longitude - history[i][c_i - 2].longitude;
                double alt_diff_i = statuses[i].altitude_m - history[i][c_i - 2].altitude_m;

                double lat_diff_j = statuses[j].latitude - history[j][c_j - 2].latitude;
                double lon_diff_j = statuses[j].longitude - history[j][c_j - 2].longitude;
                double alt_diff_j = statuses[j].altitude_m - history[j][c_j - 2].altitude_m;

                double fut_lat_i = statuses[i].latitude + lat_diff_i * 3.0;
                double fut_lon_i = statuses[i].longitude + lon_diff_i * 3.0;
                double fut_alt_i = statuses[i].altitude_m + alt_diff_i * 3.0;

                double fut_lat_j = statuses[j].latitude + lat_diff_j * 3.0;
                double fut_lon_j = statuses[j].longitude + lon_diff_j * 3.0;
                double fut_alt_j = statuses[j].altitude_m + alt_diff_j * 3.0;

                double hdist_fut = haversine_m(fut_lat_i, fut_lon_i, fut_lat_j, fut_lon_j);
                double vdist_fut = fabs(fut_alt_i - fut_alt_j);
                double dist3d_fut = sqrt(hdist_fut*hdist_fut + vdist_fut*vdist_fut);

                if (dist3d_fut < config->safety_dist && !already_warned_future[i][j]) {
                    already_warned_future[i][j] = 1;
                    printf("[AVISO DE PROXIMIDADE FUTURA] Voos %d e %d a %.0f m "
                           "em 3 passos (projeção linear)\n",
                           statuses[i].flight_id, statuses[j].flight_id, dist3d_fut);
                }
            }

            if (already_violated[i][j]) continue; /* par já tratado */

            double hdist  = haversine_m(statuses[i].latitude,
                                        statuses[i].longitude,
                                        statuses[j].latitude,
                                        statuses[j].longitude);
            double vdist  = fabs(statuses[i].altitude_m -
                                 statuses[j].altitude_m);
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
                                    ev ->timestamp_s = statuses[i].timestep_n * config->timestep;
                                    ev->flight_id_a = statuses[i].flight_id;
                                    ev->flight_id_b = statuses[j].flight_id;
                                    ev->lat_a = statuses[i].latitude;
                                    ev->lon_a = statuses[i].longitude;
                                    ev->alt_a = statuses[i].altitude_m;
                                    ev->tas_a = statuses[i].tas_ms;
                                    ev->lat_b = statuses[j].latitude;
                                    ev->lon_b = statuses[j].longitude;
                                    ev->alt_b = statuses[j].altitude_m;
                                    ev->tas_b = statuses[j].tas_ms;
                                    ev->dist3d_m = dist3d;
                                    (*event_count)++;
                                }
            }
        }
    }
}

/* ────────────────────────────────────────────────────── RELATÓRIO */

static void generate_report(FlightStatus *final_status, int n,
                             int violation_count, ViolationEvent *events, int event_count, double timestep) {
    const char *fname = "simulation_report.txt";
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
                final_status[i].flight_id, estado,
                final_status[i].remaining_fuel_kg);
        fprintf(f, "        | Tempo simulado: %.0f s (%.1f min)\n",   /* LINHA NOVA */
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
     /* US109 — detalhe de cada evento de violação */
        if (event_count > 0) {
            fprintf(f, "----------------------------------------------------------\n");
            fprintf(f, " EVENTOS DE VIOLAÇÃO DE SEGURANÇA\n");
            fprintf(f, "----------------------------------------------------------\n");
            for (int i = 0; i < event_count; i++) {
                ViolationEvent *ev = &events[i];
                fprintf(f, " [%d] T+%.0fs (passo %d) | Voos %d e %d | Dist: %.0f m\n",
                        i + 1, ev->timestamp_s, ev->timestep, ev->flight_id_a, ev->flight_id_b, ev->dist3d_m);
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

/* ─────────────────────────────────────────── PROCESSO PAI — main() */

int main(int argc, char *argv[]) {
    GlobalConfig config = {60.0, 500.0, 3, 1000};
    const char *csv_file = NULL;

    for (int i = 1; i < argc; i++) {
        if (strcmp(argv[i], "--timestep") == 0 && i + 1 < argc) {
            config.timestep = atof(argv[++i]);
        } else if (strcmp(argv[i], "--safety-dist") == 0 && i + 1 < argc) {
            config.safety_dist = atof(argv[++i]);
        } else if (strcmp(argv[i], "--max-violations") == 0 && i + 1 < argc) {
            config.max_violations = atoi(argv[++i]);
        } else if (strcmp(argv[i], "--max-history") == 0 && i + 1 < argc) {
            config.max_history = atoi(argv[++i]);
        } else if (csv_file == NULL) {
            csv_file = argv[i];
        }
    }

    if (csv_file == NULL) {
        fprintf(stderr,
                "Erro: Caminho do ficheiro de voos (CSV) não fornecido.\n"
                "Uso: %s [opções] <caminho_do_ficheiro.csv>\n"
                "Opções:\n"
                "  --timestep <segundos>        (default: 60)\n"
                "  --safety-dist <metros>       (default: 500)\n"
                "  --max-violations <n>         (default: 3)\n"
                "  --max-history <steps>        (default: 1000)\n", argv[0]);
        exit(EXIT_FAILURE);
    }

    FlightPlan plans[MAX_FLIGHTS];
    int num_flights = 0;

    if (load_flights_from_csv(csv_file, plans, &num_flights) < 0)
        exit(EXIT_FAILURE);

    if (num_flights == 0) {
        fprintf(stderr,
                "Erro: Nenhum plano de voo válido carregado de '%s'.\n",
                csv_file);
        exit(EXIT_FAILURE);
    }

    /* Registar sinais do pai */
    struct sigaction sa_int, sa_usr1;
    memset(&sa_int,  0, sizeof(sa_int));
    memset(&sa_usr1, 0, sizeof(sa_usr1));
    sa_int.sa_handler  = handle_sigint;
    sa_usr1.sa_handler = handle_sigusr1;
    sa_int.sa_flags    = SA_RESTART;
    sa_usr1.sa_flags   = SA_RESTART;
    sigaction(SIGINT,  &sa_int,  NULL);
    sigaction(SIGUSR1, &sa_usr1, NULL);
    signal(SIGPIPE, SIG_IGN); /* Ignorar SIGPIPE para evitar crashes se um filho morrer */

    int   fd_data[MAX_FLIGHTS][2];
    int   fd_ctl [MAX_FLIGHTS][2];
    pid_t pids   [MAX_FLIGHTS];

    printf("╔══════════════════════════════════════════════════════╗\n");
    printf("║      AISafe Flight Simulator — US100/101/102/103     ║\n");
    printf("║      A ler dados de: %-31s ║\n", csv_file);
    printf("║      Voos a simular: %-31d ║\n", num_flights);
    printf("╚══════════════════════════════════════════════════════╝\n\n");
    fflush(stdout);

    for (int i = 0; i < num_flights; i++) {
        if (pipe(fd_data[i]) < 0) { perror("pipe data"); exit(EXIT_FAILURE); }
        if (pipe(fd_ctl[i])  < 0) { perror("pipe ctl");  exit(EXIT_FAILURE); }

        pids[i] = fork();
        if (pids[i] < 0) { perror("fork"); exit(EXIT_FAILURE); }

        if (pids[i] == 0) {
            /* Filho — fechar extremidades não usadas */
            close(fd_data[i][0]);
            close(fd_ctl[i][1]);
            /* Fechar pipes de outros voos */
            for (int j = 0; j < i; j++) {
                close(fd_data[j][0]); close(fd_data[j][1]);
                close(fd_ctl[j][0]);  close(fd_ctl[j][1]);
            }
            execute_flight(&plans[i], fd_data[i][1], fd_ctl[i][0], &config);
            exit(EXIT_SUCCESS);
        }

        /* Pai — fechar extremidades não usadas */
        close(fd_data[i][1]); fd_data[i][1] = -1;
        close(fd_ctl[i][0]);  fd_ctl[i][0] = -1;
        printf("[Simulador] Voo %d iniciado (PID %d)\n",
               plans[i].flight_id, pids[i]);
    }
    printf("\n");

    FlightStatus current[MAX_FLIGHTS];
    FlightStatus final_status[MAX_FLIGHTS];

    FlightStatus **history = malloc(MAX_FLIGHTS * sizeof(FlightStatus*));
    for (int i = 0; i < MAX_FLIGHTS; i++) {
        history[i] = malloc(config.max_history * sizeof(FlightStatus));
    }
    int history_counts[MAX_FLIGHTS];
    memset(history_counts, 0, sizeof(history_counts));

    memset(current,      0, sizeof(current));
    memset(final_status, 0, sizeof(final_status));
    for (int i = 0; i < num_flights; i++) {
        current[i].flight_id      = plans[i].flight_id;
        current[i].phase          = -1;
        final_status[i].flight_id = plans[i].flight_id;
        final_status[i].phase     = -1;
    }

    int    finished     = 0;
    int    violation_ct = 0;
    ViolationEvent violation_events[MAX_VIOLATION_EVENTS];
    int    violation_event_count = 0;
  

    while (g_running && finished < num_flights) {

        /* --- Fase 1: enviar token de avanço --- */
        for (int i = 0; i < num_flights; i++) {
            if (fd_ctl[i][1] < 0) continue;
            char tok = STEP_TOKEN;
            if (write(fd_ctl[i][1], &tok, 1) < 0) {
                close(fd_ctl[i][1]); fd_ctl[i][1] = -1;
            }
        }

        /* --- Fase 2: ler FlightStatus --- */
        for (int i = 0; i < num_flights; i++) {
            if (fd_data[i][0] < 0) continue;

            FlightStatus s;
            ssize_t n = read(fd_data[i][0], &s, sizeof(FlightStatus));

            if (n == (ssize_t)sizeof(FlightStatus)) {
                current[i] = s;

                if (history_counts[i] < config.max_history) {
                    history[i][history_counts[i]] = s;
                    history_counts[i]++;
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
                    final_status[i] = s;
                    if (s.phase == 3)
                        printf("[Voo %d]  Chegou ao destino. "
                               "Combustível restante: %.1f kg\n\n",
                               s.flight_id, s.remaining_fuel_kg);
                    else
                        printf("[Voo %d] ⚠ Voo abortado de emergência.\n\n",
                               s.flight_id);

                    close(fd_data[i][0]); fd_data[i][0] = -1;
                    if (fd_ctl[i][1] >= 0) {
                        close(fd_ctl[i][1]); fd_ctl[i][1] = -1;
                    }
                    finished++;
                }

            } else {
                if (current[i].phase != 3 && current[i].phase != -2) {
                    printf("[Voo %d] Processo filho terminou inesperadamente.\n",
                           plans[i].flight_id);
                    final_status[i] = current[i];
                    final_status[i].phase = -2;
                }
                close(fd_data[i][0]); fd_data[i][0] = -1;
                if (fd_ctl[i][1] >= 0) {
                    close(fd_ctl[i][1]); fd_ctl[i][1] = -1;
                }
                finished++;
            }
        }

        /* --- Fase 3: deteção de violações --- */
        check_violations(current, pids, num_flights, &violation_ct, history, history_counts, &config, violation_events, &violation_event_count);

        /* --- Fase 4: terminação antecipada (BUG-2 corrigido) --- */
        if (violation_ct >= config.max_violations) {
            printf("\n[SISTEMA] LIMITE DE VIOLAÇÕES EXCEDIDO (%d)! "
                   "A abortar simulação...\n", config.max_violations);
            
            /* a) Fechar fd_ctl (desbloqueia filhos) */
            for (int k = 0; k < num_flights; k++) {
                if (fd_ctl[k][1] >= 0) {
                    close(fd_ctl[k][1]); fd_ctl[k][1] = -1;
                }
            }
            
            /* b) Enviar SIGTERM */
            for (int k = 0; k < num_flights; k++) {
                if (fd_data[k][0] >= 0) {
                    kill(pids[k], SIGTERM);
                }
            }
            
            /* c/d) Drenar e fechar fd_data */
            for (int k = 0; k < num_flights; k++) {
                if (fd_data[k][0] >= 0) {
                    int flags = fcntl(fd_data[k][0], F_GETFL, 0);
                    fcntl(fd_data[k][0], F_SETFL, flags | O_NONBLOCK);
                    char buf[256];
                    while (read(fd_data[k][0], buf, sizeof(buf)) > 0) {}
                    close(fd_data[k][0]); fd_data[k][0] = -1;
                }
            }
            break;
        }
    }

    printf("\n[Simulador] A encerrar simulação...\n");

    if (!g_running) {
        for (int i = 0; i < num_flights; i++) {
            if (fd_ctl[i][1] >= 0) {
                kill(pids[i], SIGTERM);
                close(fd_ctl[i][1]); fd_ctl[i][1] = -1;
            }
            if (fd_data[i][0] >= 0) {
                close(fd_data[i][0]); fd_data[i][0] = -1;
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
            final_status[i] = current[i];
    }

    for (int i = 0; i < MAX_FLIGHTS; i++) {
        free(history[i]);
    }
    free(history);


    generate_report(final_status, num_flights, violation_ct,violation_events, violation_event_count, config.timestep);

    printf("[Simulador] Simulação concluída. Violações detectadas: %d\n",
           violation_ct);
    return 0;
}