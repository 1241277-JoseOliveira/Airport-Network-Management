#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <signal.h>
#include <string.h>

#define NUM_FLIGHTS 3


// INTEGRAÇÃO LPROG -> SCOMP

typedef struct {
    int flight_id;
    double latitude;
    double longitude;
    double altitude;
    double speed;
    double remaining_fuel;
} FlightStatus;


 // TRATAMENTO DE SINAIS

volatile sig_atomic_t simulate = 1;

void handle_sigint(int sig) {
    simulate = 0;
}


// PROCESSO FILHO

void execute_flight_physics(int id, int write_fd) {
    FlightStatus status;
    status.flight_id = id;
    // Valores fictícios para arranque
    status.latitude = 41.262891;
    status.longitude = -8.68522;
    status.altitude = 0.0;
    status.speed = 210.0; // Referência do Excel (Climb)
    status.remaining_fuel = 35186.0;

    // Loop do Voo
    while (simulate && status.remaining_fuel > 0) {
        // --- FÓRMULAS DO EXCEL ---
        // (Mock de simulação para a US100: o avião move-se e gasta combustível)
        status.latitude += 0.01;
        status.longitude += 0.01;
        status.altitude += 50.0;
        status.remaining_fuel -= 150.0;

        // Envia o estado atualizado para o Pai via PIPE
        if (write(write_fd, &status, sizeof(FlightStatus)) < 0) {
            perror("Erro ao escrever no pipe do Voo");
            break;
        }

        // Simula o tempo
        sleep(1);
    }
}


// PROCESSO PAI

int main() {
    // A. Registar o Tratamento de Sinais
    struct sigaction act;
    memset(&act, 0, sizeof(struct sigaction));
    act.sa_handler = handle_sigint;
    act.sa_flags = SA_RESTART;

    // verificação de erros nas syscalls
    if (sigaction(SIGINT, &act, NULL) < 0) {
        perror("Erro ao configurar sigaction");
        exit(EXIT_FAILURE);
    }

    // Estruturas para Pipes e PIDs
    int fd[NUM_FLIGHTS][2]; // Um pipe dedicado por voo
    pid_t pids[NUM_FLIGHTS];

    printf("A iniciar o Simulador AISafe...\n");

    // Criação dos Voos. Pipes Unidirecionais
    for (int i = 0; i < NUM_FLIGHTS; i++) {
        if (pipe(fd[i]) < 0) {
            perror("Erro ao criar pipe");
            exit(EXIT_FAILURE);
        }

        pids[i] = fork();

        if (pids[i] < 0) {
            perror("Erro no fork");
            exit(EXIT_FAILURE);
        }

        if (pids[i] == 0) {
            /* CÓDIGO DO FILHO (O Voo) */
            close(fd[i][0]); // Fechar extremidade de leitura não usada

            execute_flight_physics(i, fd[i][1]);

            close(fd[i][1]); // Fecha a escrita antes de morrer
            exit(EXIT_SUCCESS);
        } else {
            /* CÓDIGO DO PAI */
            close(fd[i][1]); // Fechar extremidade de escrita não usada
        }
    }

    // Loop de Recolha do Pai
    while (simulate) {
        int active_pipes = 0;

        for (int i = 0; i < NUM_FLIGHTS; i++) {
            FlightStatus status;
            // Lê do Pipe do Filho 'i'
            int bytes_read = read(fd[i][0], &status, sizeof(FlightStatus));

            if (bytes_read > 0) {
                printf("[Simulador] Voo %d na posição (%.4f, %.4f) | Alt: %.0fm | Combustível: %.0f L\n",
                        status.flight_id, status.latitude, status.longitude, status.altitude, status.remaining_fuel);
                active_pipes++;
            }
        }

        // Se read retornar 0 bytes lidos em todos os pipes, todos os voos terminaram (EOF)
        if (active_pipes == 0) {
            printf("\nTodos os voos terminaram as suas rotas.\n");
            break;
        }
    }

    // Término Limpo e Prevenção de Zombies
    printf("A encerrar o simulador e a recolher processos...\n");
    for (int i = 0; i < NUM_FLIGHTS; i++) {
        int wstatus;
        waitpid(pids[i], &wstatus, 0); // Pai bloqueia até confirmar a morte de cada filho
        close(fd[i][0]);               // Limpa o FD residual do lado do Pai
    }

    printf("Simulação terminada com sucesso.\n");
    return 0;
}