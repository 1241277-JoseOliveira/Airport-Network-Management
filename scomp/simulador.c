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
 * Integração EAPLI/LPROG:
 * - Leitura de planos de voo a partir de ficheiro CSV gerado pelo Java.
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


 // ESTRUTURAS DE DADOS DE VOO

#define MAX_FLIGHTS 100
#define MAX_SEGMENTS 20

// --- US102 ---
#define MAX_VIOLATIONS 3
volatile sig_atomic_t terminate_flag = 0;
// -------------------------------

typedef struct {
    char type[32];      /* "Climb", "Cruise", "Descend" */
    double lat_init;
    double lon_init;
    double alt_init;
    double speed;       /* Velocidade alvo / IAS (knots) */
    double lat_target;
    double lon_target;
    double alt_target;
} FlightSegment;

typedef struct {
    int flight_id;
    int num_segments;
    FlightSegment segments[MAX_SEGMENTS];
} FlightPlan;

 // CONSTANTES — extraídas do Excel e do JSON

#define TIMESTEP      60.0    /* segundos — sheet "Climb", célula B1           */
#define SAFETY_DIST   500.0   /* metros — limiar de violação de proximidade    */

/* ISA (International Standard Atmosphere) — sheet "Constants"               */
#define T0            288.2   /* K   — temperatura ao nível do mar            */
#define LAMBDA       -0.0065  /* K/m — lapse rate (troposfera)                */
#define RHO0          1.2250  /* kg/m³ — densidade ao nível do mar            */
#define P0          101325.0  /* Pa  — pressão ao nível do mar                */
#define R_GAS         287.0   /* J/(kg·K)                                     */
#define GAMMA         1.4     /* razão de calores específicos                 */
#define G             9.81    /* m/s²                                         */
#define KNOT          0.51444 /* m/s por nó                                   */

/* Parâmetros da aeronave — sheets "Climb" / "Cruise" / "Descend"            */
#define WING_AREA     845.0   /* m²  — sheet Climb, B2                        */
#define ASPECT_RATIO    7.53  /* —   — sheet Climb, B3                        */
#define OSWALD_E        0.84  /* —   — sheet Climb, B4 (factor de Oswald)     */
#define EMPTY_WEIGHT 276800.0 /* kg  — sheet Climb, B5                        */
#define PAYLOAD       42800.0 /* kg  — sheet Climb, B6                        */
#define CD0             0.02  /* —   — drag parasita base (colunas Excel)     */
#define NUM_ENGINES       4   /* —   — sheet Climb, B12                       */
#define THRUST_LAPS     0.96  /* —   — sheet Climb, B11 (lapse de impulso)    */
#define TSFC         1.6e-4   /* N/N/s — sheet Climb, B10 (consumo espec.)    */

#define THRUST_V0    338000.0 /* N  — velocidade = 0 (sheet Climb, C7)        */
#define THRUST_V_MAX 180000.0 /* N  — velocidade máx. (sheet Climb, D7)       */
#define THRUST_V_REF   0.9    /* Mach de referência (sheet Climb, D6)         */

#define FUEL_INITIAL_KG 28290.0  /* kg  — ponto de entrada na descida         */

#define TROPOPAUSE  11000.0


 // ESTRUTURA DE DADOS PARTILHADA VIA PIPE

typedef struct {
    int    flight_id;
    int    phase;         /* 0=climb, 1=cruise, 2=descend, 3=finished         */
    double latitude;
    double longitude;
    double altitude_m;
    double ias_knots;
    double tas_ms;
    double remaining_fuel_kg;
    double distance_m;    /* distância acumulada desde a partida              */
    int    timestep_n;    /* número do passo de simulação                     */
} FlightStatus;

 // SINAIS

volatile sig_atomic_t g_running   = 1;  /* 1 = simulação activa              */
volatile sig_atomic_t g_violation  = 0;  /* flag: SIGUSR1 recebido            */

static void handle_sigint(int sig)  { (void)sig; g_running = 0; }
static void handle_sigusr1(int sig) { (void)sig; g_violation = 1; }

// --- US102 (Handlers específicos do filho) ---
static void handle_violation_child(int sig) {
    (void)sig;
    const char msg[] = "\n[VOO ALERT] SIGUSR1 recebido: Violação de proximidade! (Outros sinais bloqueados)\n";
    write(STDOUT_FILENO, msg, sizeof(msg) - 1);
}

static void handle_termination_child(int sig) {
    (void)sig;
    const char msg[] = "\n[VOO] SIGTERM recebido. A abortar voo e iniciar cleanup...\n";
    write(STDOUT_FILENO, msg, sizeof(msg) - 1);
    terminate_flag = 1;
}
// ---------------------------------------------------------------


 // PARSING DO FICHEIRO CSV

static int load_flights_from_csv(const char* filepath, FlightPlan* plans, int* num_flights) {
    FILE* file = fopen(filepath, "r");
    if (!file) {
        perror("Erro ao abrir ficheiro CSV");
        return -1;
    }

    char line[512];
    *num_flights = 0;
    int is_first_line = 1;

    while (fgets(line, sizeof(line), file)) {
        // Ignorar linha de cabeçalho
        if (is_first_line && strstr(line, "FlightID")) {
            is_first_line = 0;
            continue;
        }
        is_first_line = 0;

        int flight_id;
        char type[32];
        double lat_init, lon_init, alt_init, speed, lat_target, lon_target, alt_target;

        // Parse usando sscanf: FlightID,Type,LatInit,LonInit,AltInit,Speed,LatTarget,LonTarget,AltTarget
        if (sscanf(line, "%d,%31[^,],%lf,%lf,%lf,%lf,%lf,%lf,%lf",
                   &flight_id, type, &lat_init, &lon_init, &alt_init,
                   &speed, &lat_target, &lon_target, &alt_target) == 9) {

            // Procurar se o voo já existe na lista
            int plan_idx = -1;
            for (int i = 0; i < *num_flights; i++) {
                if (plans[i].flight_id == flight_id) {
                    plan_idx = i;
                    break;
                }
            }

            // Criar novo voo se não existir
            if (plan_idx == -1) {
                if (*num_flights >= MAX_FLIGHTS) {
                    fprintf(stderr, "Aviso: Limite máximo de %d voos atingido.\n", MAX_FLIGHTS);
                    break;
                }
                plan_idx = *num_flights;
                plans[plan_idx].flight_id = flight_id;
                plans[plan_idx].num_segments = 0;
                (*num_flights)++;
            }

            // Adicionar segmento ao plano de voo
            int seg_idx = plans[plan_idx].num_segments;
            if (seg_idx < MAX_SEGMENTS) {
                strncpy(plans[plan_idx].segments[seg_idx].type, type, sizeof(plans[plan_idx].segments[seg_idx].type) - 1);
                plans[plan_idx].segments[seg_idx].type[31] = '\0';
                plans[plan_idx].segments[seg_idx].lat_init = lat_init;
                plans[plan_idx].segments[seg_idx].lon_init = lon_init;
                plans[plan_idx].segments[seg_idx].alt_init = alt_init;
                plans[plan_idx].segments[seg_idx].speed = speed;
                plans[plan_idx].segments[seg_idx].lat_target = lat_target;
                plans[plan_idx].segments[seg_idx].lon_target = lon_target;
                plans[plan_idx].segments[seg_idx].alt_target = alt_target;
                plans[plan_idx].num_segments++;
            }
        }
    }

    fclose(file);
    return 0;
}

 // FUNÇÕES FÍSICAS — implementação das colunas do Excel

static double isa_temperature(double alt_m) {
    if (alt_m >= TROPOPAUSE) return 216.7;
    return T0 + LAMBDA * alt_m;
}

static double isa_density(double alt_m) {
    if (alt_m < TROPOPAUSE) {
        double T = isa_temperature(alt_m);
        double exp_val = G / (-LAMBDA * R_GAS) - 1.0;
        return RHO0 * pow(T / T0, exp_val);
    } else {
        double T_trop = isa_temperature(TROPOPAUSE);
        double exp_trop = G / (-LAMBDA * R_GAS) - 1.0;
        double rho_trop = RHO0 * pow(T_trop / T0, exp_trop);
        return rho_trop * exp(-G * (alt_m - TROPOPAUSE) / (R_GAS * 216.7));
    }
}

static double speed_of_sound(double alt_m) {
    return sqrt(GAMMA * R_GAS * isa_temperature(alt_m));
}

static double ias_to_tas(double ias_knots, double alt_m) {
    double ias_ms = ias_knots * KNOT;
    double rho    = isa_density(alt_m);
    return ias_ms * sqrt(RHO0 / rho);
}

static double thrust_at_altitude(double tas_ms, double alt_m) {
    double a_sl    = speed_of_sound(0.0);
    double mach_sl = (tas_ms > 0 ? tas_ms / speed_of_sound(alt_m) : 0.0);
    double mach_ref = THRUST_V_REF;
    double t_sl = THRUST_V0 + (THRUST_V_MAX - THRUST_V0) * (mach_sl / mach_ref);
    if (t_sl < THRUST_V_MAX) t_sl = THRUST_V_MAX;
    (void)a_sl;
    double rho_ratio = isa_density(alt_m) / RHO0;
    return t_sl * pow(rho_ratio, 0.75) * NUM_ENGINES;
}

static double fuel_flow_kgs(double thrust_n) {
    return TSFC * thrust_n;
}

static void update_position(double *lat, double *lon,
                             double dest_lat, double dest_lon,
                             double dist_m) {
    const double R = 6371000.0;
    double dlat = dest_lat - *lat;
    double dlon = dest_lon - *lon;
    double bearing = atan2(dlon, dlat);
    double d_rad = dist_m / R;
    *lat += (d_rad * cos(bearing)) * (180.0 / M_PI);
    *lon += (d_rad * sin(bearing)) * (180.0 / M_PI);
}

 // PROCESSO FILHO — simula um voo completo iterando pelos segmentos

static void execute_flight(FlightPlan *plan, int write_fd) {
    struct sigaction sa_int, sa_usr1;
    memset(&sa_int,  0, sizeof(sa_int));
    memset(&sa_usr1, 0, sizeof(sa_usr1));
    sa_int.sa_handler  = handle_sigint;

    // --- US102 ---
    sa_usr1.sa_handler = handle_violation_child; // Usa o handler com printf seguro (write)
    sa_int.sa_flags    = SA_RESTART;
    sa_usr1.sa_flags   = SA_RESTART;
    sigfillset(&sa_usr1.sa_mask); // Bloqueia todos os outros sinais enquanto trata SIGUSR1

    sigaction(SIGINT,  &sa_int,  NULL);
    sigaction(SIGUSR1, &sa_usr1, NULL);

    // Preparar handler para SIGTERM (Early Termination)
    struct sigaction sa_term;
    memset(&sa_term, 0, sizeof(sa_term));
    sa_term.sa_handler = handle_termination_child;
    sa_term.sa_flags = 0;
    sigemptyset(&sa_term.sa_mask);
    sigaction(SIGTERM, &sa_term, NULL);
    // -----------------------------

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
        s.latitude   = 41.262891;
        s.longitude  = -8.68522;
        s.altitude_m = 69.0;
        s.ias_knots  = 210.0;
    }

    s.tas_ms             = ias_to_tas(s.ias_knots, s.altitude_m);
    s.remaining_fuel_kg  = FUEL_INITIAL_KG;
    s.distance_m         = 0.0;
    s.timestep_n         = 0;

    int current_seg_idx = 0;

    /* --- LOOP PRINCIPAL DE SIMULAÇÃO --- */
    // --- US102: Adicionado !terminate_flag ---
    while (g_running && !terminate_flag && s.remaining_fuel_kg > 0.0 && current_seg_idx < plan->num_segments) {
        if (g_violation) {
            g_violation = 0;
            printf("[Voo %d] AVISO: violação de segurança detectada!\n", plan->flight_id);
            fflush(stdout);
        }

        FlightSegment *seg = &plan->segments[current_seg_idx];

        /* Definir a fase da simulação para relatórios */
        if (strcasecmp(seg->type, "Climb") == 0) s.phase = 0;
        else if (strcasecmp(seg->type, "Cruise") == 0) s.phase = 1;
        else if (strcasecmp(seg->type, "Descend") == 0) s.phase = 2;
        else s.phase = -1; /* Desconhecido */

        double dh_dt = 0.0;
        double dist_step = 0.0;
        double fuel_step = 0.0;

        switch (s.phase) {

        // Climb
        case 0:
            s.ias_knots = seg->speed;
            s.tas_ms    = ias_to_tas(s.ias_knots, s.altitude_m);

            {
                double rho   = isa_density(s.altitude_m);
                double cl    = 2.0 * (EMPTY_WEIGHT + PAYLOAD + s.remaining_fuel_kg)
                               * G / (rho * s.tas_ms * s.tas_ms * WING_AREA);
                double ar    = ASPECT_RATIO;
                double cd    = CD0 + cl*cl / (M_PI * ar * OSWALD_E);
                double drag  = 0.5 * rho * s.tas_ms * s.tas_ms * WING_AREA * cd;
                double thr   = thrust_at_altitude(s.tas_ms, s.altitude_m);
                double mass  = EMPTY_WEIGHT + PAYLOAD + s.remaining_fuel_kg;
                dh_dt        = (thr - drag) / (mass * G / s.tas_ms);
                if (dh_dt < 0.5)  dh_dt = 0.5;
                if (dh_dt > 30.0) dh_dt = 30.0;

                double horiz_v = sqrt(fmax(0.0, s.tas_ms*s.tas_ms - dh_dt*dh_dt));
                dist_step  = horiz_v * TIMESTEP;
                fuel_step  = fuel_flow_kgs(thr) * TIMESTEP;
            }

            s.altitude_m += dh_dt * TIMESTEP;
            if (s.altitude_m >= seg->alt_target) {
                s.altitude_m = seg->alt_target;
                current_seg_idx++;
            }
            break;

        // Cruise
        case 1:
            s.ias_knots = seg->speed;
            s.tas_ms    = ias_to_tas(s.ias_knots, s.altitude_m);
            dh_dt       = 0.0;
            {
                double thr  = thrust_at_altitude(s.tas_ms, s.altitude_m);
                dist_step   = s.tas_ms * TIMESTEP;
                fuel_step   = fuel_flow_kgs(thr) * TIMESTEP;
            }

            {
                double dlat = seg->lat_target - s.latitude;
                double dlon = seg->lon_target - s.longitude;
                double dist_to_end = sqrt(dlat*dlat + dlon*dlon) * 111000.0;
                if (dist_to_end < dist_step) {
                    s.latitude   = seg->lat_target;
                    s.longitude  = seg->lon_target;
                    current_seg_idx++;
                }
            }
            break;

        // Descend
        case 2:
            s.ias_knots = seg->speed;
            s.tas_ms    = ias_to_tas(s.ias_knots, s.altitude_m);
            dh_dt       = -10.0; /* aprox 2000 ft/min de descida padrão */
            {
                double rho  = isa_density(s.altitude_m);
                double cl   = 2.0 * (EMPTY_WEIGHT + PAYLOAD + s.remaining_fuel_kg)
                              * G / (rho * s.tas_ms * s.tas_ms * WING_AREA);
                double ar   = ASPECT_RATIO;
                double cd   = CD0 + cl*cl / (M_PI * ar * OSWALD_E);
                double drag = 0.5 * rho * s.tas_ms * s.tas_ms * WING_AREA * cd;

                double horiz_v = sqrt(fmax(0.0, s.tas_ms*s.tas_ms - dh_dt*dh_dt));
                dist_step  = horiz_v * TIMESTEP;
                fuel_step  = fuel_flow_kgs(drag * 0.05) * TIMESTEP; /* Idle thrust */
            }

            s.altitude_m += dh_dt * TIMESTEP;
            if (s.altitude_m <= seg->alt_target) {
                s.altitude_m = seg->alt_target;
                current_seg_idx++;
            }
            break;

        default:
            current_seg_idx = plan->num_segments;
            break;
        }

        /* Atualizar posição apenas se o voo não tiver terminado */
        if (current_seg_idx <= plan->num_segments) {
            FlightSegment *curr_seg = &plan->segments[current_seg_idx < plan->num_segments ? current_seg_idx : plan->num_segments - 1];
            update_position(&s.latitude, &s.longitude, curr_seg->lat_target, curr_seg->lon_target, dist_step);
            s.distance_m += dist_step;
        }

        s.remaining_fuel_kg -= fuel_step;
        if (s.remaining_fuel_kg < 0.0) s.remaining_fuel_kg = 0.0;
        s.timestep_n++;

        ssize_t written = write(write_fd, &s, sizeof(FlightStatus));
        if (written < 0) {
            perror("Filho: erro ao escrever no pipe");
            break;
        }

        sleep(1);
    }

    // --- US102 ---
    s.phase = terminate_flag ? -2 : 3; /* Se terminou prematuramente por SIGTERM envia fase -2 (Abortado), se não envia 3 (Concluído) */
    // -----------------------------
    write(write_fd, &s, sizeof(FlightStatus));
    close(write_fd);
}


 // DETECÇÃO DE VIOLAÇÕES

static double haversine_m(double lat1, double lon1, double lat2, double lon2) {
    const double R = 6371000.0;
    double dlat = (lat2 - lat1) * M_PI / 180.0;
    double dlon = (lon2 - lon1) * M_PI / 180.0;
    double a    = sin(dlat/2)*sin(dlat/2)
                + cos(lat1*M_PI/180.0)*cos(lat2*M_PI/180.0)
                  *sin(dlon/2)*sin(dlon/2);
    return 2.0 * R * asin(sqrt(a));
}

static void check_violations(FlightStatus *statuses, pid_t *pids, int n,
                              int *violation_count) {
    for (int i = 0; i < n; i++) {
        if (statuses[i].phase >= 3 || statuses[i].phase < 0) continue; // Ignora se concluído ou abortado
        for (int j = i+1; j < n; j++) {
            if (statuses[j].phase >= 3 || statuses[j].phase < 0) continue;
            double hdist = haversine_m(statuses[i].latitude, statuses[i].longitude,
                                       statuses[j].latitude, statuses[j].longitude);
            double vdist = fabs(statuses[i].altitude_m - statuses[j].altitude_m);
            double dist3d = sqrt(hdist*hdist + vdist*vdist);
            if (dist3d < SAFETY_DIST) {
                (*violation_count)++;
                printf("[VIOLAÇÃO] Voos %d e %d a %.0f m de distância! "
                       "(h=%.0f m, v=%.0f m)\n",
                       statuses[i].flight_id, statuses[j].flight_id,
                       dist3d, hdist, vdist);
                fflush(stdout);
                kill(pids[i], SIGUSR1);
                kill(pids[j], SIGUSR1);
            }
        }
    }
}


 // RELATÓRIO

static void generate_report(FlightStatus *final_status, int n,
                             int violation_count, double elapsed_sim_s) {
    const char *fname = "simulation_report.txt";
    FILE *f = fopen(fname, "w");
    if (!f) { perror("Erro ao criar relatório"); return; }

    fprintf(f, "==========================================================\n");
    fprintf(f, " RELATÓRIO DE SIMULAÇÃO — AISafe Flight Simulator\n");
    fprintf(f, "==========================================================\n");
    fprintf(f, " Voos simulados: %d\n", n);
    fprintf(f, " Tempo simulado: %.0f s (%.1f min)\n",
            elapsed_sim_s, elapsed_sim_s / 60.0);
    fprintf(f, " Violações     : %d\n", violation_count);
    fprintf(f, "----------------------------------------------------------\n");

    int all_ok = 1;
    for (int i = 0; i < n; i++) {
        const char *estado = (final_status[i].phase == 3) ? "CONCLUÍDO" : "ABORTADO";
        if (final_status[i].phase != 3) all_ok = 0;
        fprintf(f, " Voo %d | Estado: %-10s | Combustível restante: %.1f kg\n",
                final_status[i].flight_id, estado,
                final_status[i].remaining_fuel_kg);
        fprintf(f, "        | Posição final: (%.4f°, %.4f°) | Alt: %.0f m\n",
                final_status[i].latitude, final_status[i].longitude,
                final_status[i].altitude_m);
        fprintf(f, "        | Passos: %d | Distância: %.0f km\n",
                final_status[i].timestep_n,
                final_status[i].distance_m / 1000.0);
    }
    fprintf(f, "----------------------------------------------------------\n");
    fprintf(f, " Resultado: %s\n",
            (all_ok && violation_count == 0) ? "APROVADO ✓"
          : (all_ok)                         ? "APROVADO COM AVISOS ⚠"
          :                                    "REPROVADO ✗");
    fprintf(f, "==========================================================\n");
    fclose(f);
    printf("\n[Simulador] Relatório guardado em '%s'\n", fname);
}


 // * PROCESSO PAI — main()

int main(int argc, char *argv[]) {
    if (argc < 2) {
        fprintf(stderr, "Erro: Caminho do ficheiro de voos (CSV) não fornecido.\n");
        fprintf(stderr, "Uso: %s <caminho_do_ficheiro.csv>\n", argv[0]);
        exit(EXIT_FAILURE);
    }

    /* Carregar os voos a partir do CSV */
    FlightPlan plans[MAX_FLIGHTS];
    int num_flights = 0;

    if (load_flights_from_csv(argv[1], plans, &num_flights) < 0) {
        exit(EXIT_FAILURE);
    }

    if (num_flights == 0) {
        fprintf(stderr, "Erro: Nenhum plano de voo válido carregado do ficheiro '%s'.\n", argv[1]);
        exit(EXIT_FAILURE);
    }

    /* Registar sinais */
    struct sigaction sa_int, sa_usr1;
    memset(&sa_int,  0, sizeof(sa_int));
    memset(&sa_usr1, 0, sizeof(sa_usr1));
    sa_int.sa_handler  = handle_sigint;
    sa_usr1.sa_handler = handle_sigusr1;
    sa_int.sa_flags    = SA_RESTART;
    sa_usr1.sa_flags   = SA_RESTART;

    if (sigaction(SIGINT,  &sa_int,  NULL) < 0) { perror("sigaction SIGINT");  exit(EXIT_FAILURE); }
    if (sigaction(SIGUSR1, &sa_usr1, NULL) < 0) { perror("sigaction SIGUSR1"); exit(EXIT_FAILURE); }

    /* Criar pipes e processos filho */
    int     fd[MAX_FLIGHTS][2];
    pid_t   pids[MAX_FLIGHTS];

    printf("╔══════════════════════════════════════════════════════╗\n");
    printf("║      AISafe Flight Simulator — US100/SCOMP           ║\n");
    printf("║      A ler dados de: %-31s ║\n", argv[1]);
    printf("║      Voos a simular: %-31d ║\n", num_flights);
    printf("╚══════════════════════════════════════════════════════╝\n\n");
    fflush(stdout);

    for (int i = 0; i < num_flights; i++) {
        if (pipe(fd[i]) < 0) { perror("pipe"); exit(EXIT_FAILURE); }

        /* Tornar o fd de leitura não-bloqueante no pai */
        int flags = fcntl(fd[i][0], F_GETFL, 0);
        fcntl(fd[i][0], F_SETFL, flags | O_NONBLOCK);

        pids[i] = fork();
        if (pids[i] < 0) { perror("fork"); exit(EXIT_FAILURE); }

        if (pids[i] == 0) {
            /* Processo filho */
            close(fd[i][0]);
            execute_flight(&plans[i], fd[i][1]);
            exit(EXIT_SUCCESS);
        } else {
            /* Processo pai — fechar extremidade de escrita */
            close(fd[i][1]);
            printf("[Simulador] Voo %d iniciado (PID %d)\n", plans[i].flight_id, pids[i]);
        }
    }
    printf("\n");

    /* Estado actual de cada voo (para detecção de violações)  */
    FlightStatus current[MAX_FLIGHTS];
    memset(current, 0, sizeof(current));
    for (int i = 0; i < num_flights; i++) {
        current[i].flight_id = plans[i].flight_id;
        current[i].phase     = -1;  /* ainda sem dados                       */
    }

    int    finished     = 0;
    int    violation_ct = 0;
    time_t t_start      = time(NULL);

    /* Loop de recolha e sincronização  */
    while (g_running && finished < num_flights) {
        fd_set read_fds;
        FD_ZERO(&read_fds);
        int maxfd = 0;

        for (int i = 0; i < num_flights; i++) {
            if (fd[i][0] >= 0) {
                FD_SET(fd[i][0], &read_fds);
                if (fd[i][0] > maxfd) maxfd = fd[i][0];
            }
        }

        /* select() com timeout de 2 s para não bloquear indefinidamente     */
        struct timeval tv = { .tv_sec = 2, .tv_usec = 0 };
        int ready = select(maxfd + 1, &read_fds, NULL, NULL, &tv);

        if (ready < 0) {
            if (g_running) perror("select");
            break;
        }

        /* Ler de todos os pipes prontos */
        for (int i = 0; i < num_flights; i++) {
            if (fd[i][0] < 0 || !FD_ISSET(fd[i][0], &read_fds)) continue;

            FlightStatus s;
            ssize_t n = read(fd[i][0], &s, sizeof(FlightStatus));
            if (n == sizeof(FlightStatus)) {
                current[i] = s;
                const char *fase[] = {"SUBIDA", "CRUZEIRO", "DESCIDA", "FIM"};
                printf("[Voo %d | passo %3d | %s] "
                       "Pos(%.3f°,%.3f°) Alt=%.0fm "
                       "IAS=%.0fkt TAS=%.0fm/s Fuel=%.0fkg\n",
                       s.flight_id, s.timestep_n,
                       (s.phase >= 0 && s.phase <= 3) ? fase[s.phase] : "?",
                       s.latitude, s.longitude, s.altitude_m,
                       s.ias_knots, s.tas_ms, s.remaining_fuel_kg);
                fflush(stdout);

                // --- US102 (Verifica se foi concluído ou abortado precocemente) ---
                if (s.phase == 3 || s.phase == -2) {
                    if (s.phase == 3) {
                        printf("[Voo %d] ✓ Chegou ao destino. Combustível restante: %.1f kg\n\n",
                               s.flight_id, s.remaining_fuel_kg);
                    } else {
                        printf("[Voo %d] ⚠ Voo abortado de emergência devido a risco de colisão.\n\n",
                               s.flight_id);
                    }
                    close(fd[i][0]);
                    fd[i][0] = -1;
                    finished++;
                }
                // ----------------------------------------------------------------------------------

            } else if (n == 0) {
                /* EOF — filho terminou sem enviar fase=3 (abortado)         */
                if (current[i].phase != 3 && current[i].phase != -2) {
                    printf("[Voo %d] Processo filho terminou inesperadamente.\n",
                           plans[i].flight_id);
                }
                close(fd[i][0]);
                fd[i][0] = -1;
                finished++;
            }
        }

        /* Detecção de violações após cada ronda de leituras                */
        check_violations(current, pids, num_flights, &violation_ct);

        // --- US102 (Terminação Antecipada) ---
        if (violation_ct >= MAX_VIOLATIONS) {
            printf("\n[SISTEMA] LIMITE DE VIOLAÇÕES EXCEDIDO (%d)! A abortar simulação ativamente...\n", MAX_VIOLATIONS);
            for (int k = 0; k < num_flights; k++) {
                if (fd[k][0] >= 0) kill(pids[k], SIGTERM); // Notifica filhos ativamente a voar
            }
            break; // O Pai sai do loop e avança para a espera e relatório
        }
        // -------------------------------------------------------
    }

    /* Encerramento ordenado */
    printf("\n[Simulador] A encerrar simulação...\n");

    /* Se interrompido (Ctrl+C), enviar SIGTERM aos filhos que ainda correm  */
    if (!g_running) {
        for (int i = 0; i < num_flights; i++) {
            if (fd[i][0] >= 0) {
                kill(pids[i], SIGTERM);
                close(fd[i][0]);
                fd[i][0] = -1;
            }
        }
    }

    /* Aguardar todos os processos filho */
    for (int i = 0; i < num_flights; i++) {
        int wstatus;
        waitpid(pids[i], &wstatus, 0);
        if (WIFEXITED(wstatus))
            printf("[Simulador] Voo %d (PID %d) terminou com código %d.\n",
                   plans[i].flight_id, pids[i], WEXITSTATUS(wstatus));
    }

    /* Tempo de simulação decorrido */
    double elapsed = difftime(time(NULL), t_start);

    /* Gerar relatório final */
    generate_report(current, num_flights, violation_ct, elapsed);

    printf("[Simulador] Simulação concluída. Violações detectadas: %d\n",
           violation_ct);
    return 0;
}