# SCOMP — Sprint 2: Simulador de Voos AISafe

## Diagrama de Componentes

![Diagrama_Componentes](diagrama_componentes_scomp.png)

Comunicação Inter-processo:
  fd_data[i]:  Filho → Pai   (FlightStatus, binário, sizeof=~80 bytes)
  fd_ctl[i] :  Pai  → Filho  (1 byte STEP_TOKEN = 0x01)

Sinais:
  SIGINT  → pai e filhos: paragem ordenada (g_running = 0)
  SIGTERM → filhos: abortar voo + cleanup (terminate_flag = 1)
  SIGUSR1 → filhos: notificação de violação de proximidade
             (bloqueia todos os outros sinais durante o handler)

Ficheiros produzidos:
  simulation_report.txt  — relatório final da simulação


## Abordagem seguida em cada US

### US100 — Simular voos numa área

Implementado em C com `fork()` por cada voo carregado do CSV. O processo pai
cria dois pipes por filho: um de dados (`fd_data`) e um de controlo (`fd_ctl`).
Os parâmetros de simulação (timestep, safety-dist, max-violations, max-history)
são configuráveis por linha de comando. Todos os parâmetros são validados antes
do arranque. O processo pai mantém o array `FlightStatus current[]` com a
posição actual de cada voo e `FlightStatus **history` com o histórico completo.

**Implementado com sucesso.**

### US101 — Capturar e processar movimentos de voo

Cada processo filho escreve uma estrutura `FlightStatus` no seu pipe de dados
após cada passo calculado. O pai lê essa estrutura (read bloqueante),
actualiza `current[i]` e guarda a posição em `history[i][history_counts[i]++]`
até ao limite `config.max_history`. O histórico é depois usado pela detecção
de violações (extrapolação linear em 3 passos futuros).

**Implementado com sucesso.**

### US102 — Detectar violações de segurança em tempo real

A função `check_violations()` é chamada pelo pai após cada ronda de leituras.
Para cada par (i, j) de voos activos calcula a distância 3D com Haversine
(componente horizontal) + diferença de altitude (componente vertical). Se
`dist3d < config.safety_dist`:
- A violação é registada na matriz `already_violated[i][j]` (FIX-1: sem
  `memset`, para não contar o mesmo par duas vezes).
- O contador `violation_count` incrementa.
- São enviados `SIGUSR1` aos dois processos filho via `kill()`.
- O evento é guardado em `ViolationEvent violation_events[]` para o relatório
  (US109).
- Se `violation_count >= config.max_violations`, os pipes de controlo são
  fechados, é enviado `SIGTERM` a todos os filhos, e a simulação termina.

O filho trata `SIGUSR1` com `sigfillset(&sa_usr1.sa_mask)`, bloqueando todos
os outros sinais durante o handler, conforme exigido.

**Implementado com sucesso.**

### US103 — Sincronizar execução por time step (lockstep)

Implementado com o pipe de controlo (`fd_ctl`). Protocolo por passo:

1. O pai envia `STEP_TOKEN` (byte `0x01`) a cada filho activo.
2. O filho faz `read(ctl_fd, &tok, 1)` — bloqueante — antes de calcular.
3. O filho calcula o passo e escreve `FlightStatus` no pipe de dados.
4. O pai lê o `FlightStatus` de **todos** os filhos activos antes de avançar.

Isto garante progressão determinista em lockstep: o pai só avança ao passo
seguinte após ter recebido as posições de todos os filhos activos. Filhos que
terminaram têm os seus pipes fechados e são excluídos das iterações seguintes.

**Implementado com sucesso.**

---

## O que foi e não foi implementado

| Requisito | Estado | Observação |
|---|---|---|
| US100 — fork/pipe/simulação física |  Completo | gcc -lm |
| US101 — histórico de posições |  Completo | array history[][] com max_history |
| US102 — deteção + SIGUSR1 + SIGTERM |  Completo | FIX-1 aplicado |
| US103 — sincronização lockstep |  Completo | pipe CTL com STEP_TOKEN |
| US109 — relatório com eventos de violação |  Completo | simulation_report.txt |
| Física ISA completa (densidade, TAS, thrust) | Completo | isa_density, ias_to_tas |
| Antecipação de violação futura (3 passos) |  Completo | extrapolação linear |
| Múltiplos segmentos por voo (Climb/Cruise/Descend) |  Completo | |
| Threads (US105/US106) |  Não implementado | Sprint 3 |
| Memória partilhada / semáforos (US105/US108) |  Não implementado | Sprint 3 |
| Servidor UDP de logging (US113) |  Não implementado | Sprint 3 |
| Visualização HTTP (US114) |  Não implementado | Sprint 3 |

---

## Como compilar e executar

### Compilação

```bash
gcc -Wall -Wextra -o simulador simulador.c -lm
```

### Formato do ficheiro CSV de entrada

```
FlightID,Type,Lat_Init,Lon_Init,Alt_Init,Speed,Lat_Target,Lon_Target,Alt_Target,Fuel_kg,WingArea,AspectRatio,OswaldE,EmptyWeight,Payload,NumEngines,TSFC,Thrust_V0,Thrust_Vmax
```

Cada linha representa um segmento de voo. Voos com o mesmo `FlightID` têm
múltiplas linhas (uma por segmento: Climb, Cruise, Descend).

### Execução básica

```bash
./simulador voos.csv
```

### Execução com parâmetros personalizados

```bash
./simulador voos.csv --safety-dist 1000 --max-violations 5
```

| Parâmetro | Descrição | Default |
|---|---|---|
| `--safety-dist <m>` | Distância mínima de segurança entre voos (metros) | 500 |
| `--max-violations <n>` | Violações máximas antes de abortar | 3 |
| `--max-history <n>` | Passos de histórico de posições por voo | 1000 |

### Output esperado (stdout)

```
╔══════════════════════════════════════════════════════╗
║      AISafe Flight Simulator — US100/101/102/103     ║
║      A ler dados de: voos.csv                        ║
║      Voos a simular: 2                               ║
╚══════════════════════════════════════════════════════╝

[Simulador] Voo 1 iniciado (PID 12345)
[Simulador] Voo 2 iniciado (PID 12346)

[Voo 1 | passo   1 | SUBIDA] Pos(38.781°,-9.136°) Alt=660m IAS=300kt TAS=314m/s Fuel=18000kg
[Voo 2 | passo   1 | SUBIDA] Pos(41.242°,-8.681°) Alt=660m IAS=300kt TAS=314m/s Fuel=15000kg
...
[Voo 1]  Chegou ao destino. Combustível restante: 3241.7 kg

[Simulador] Relatório guardado em 'simulation_report.txt'
[Simulador] Simulação concluída. Violações detectadas: 0
```

### Ficheiro de relatório gerado (simulation_report.txt)

```
==========================================================
 RELATÓRIO DE SIMULAÇÃO — AISafe Flight Simulator
==========================================================
 Voos simulados: 2
 Timestep       : 60 s
 Violações     : 0
----------------------------------------------------------
 Voo 1 | Estado: CONCLUÍDO   | Combustível restante: 3241.7 kg
        | Tempo simulado: 7200 s (120.0 min)
        | Posição final: (41.1706°, 2.0714°) | Alt: 0 m
        | Passos: 120 | Distância: 1642 km
----------------------------------------------------------
 Resultado: APROVADO
==========================================================
```

---

## Auto-avaliação da contribuição do grupo

| Elemento | Contribuição (%) | 
| [1241187 Miguel Pereira] | 35% | 
| [1241277 José Oliveira] | 20% | 
| [1241243 Marília Lopes] | 20% | 
| [1241883 Diogo Oliveira] | 10% | 
| [1241285 Rafel Capão] |15% |


