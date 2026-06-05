# US083 - Core Flight DSL Specification

## 1. Introduction
The Core Flight Domain Specific Language (DSL) is designed to facilitate the importation of flight plans into the AlSafe system in a human-readable and highly structured format. By providing a clear syntax and specific vocabulary tailored to aviation, this DSL enables domain experts to define flight schedules, routes, and operational parameters reliably and unambiguously.

## 2. Informal Lexical Specification
The language's lexical elements define the fundamental building blocks (tokens) used to construct a flight plan.

- **Keywords:** The language uses specific reserved words that dictate the structure of the flight plan. These keywords are treated as case-insensitive during processing. The current keywords are: `FLIGHT`, `TYPE`, `COMMERCIAL`, `CARGO`, `DEPARTURE`, `ARRIVAL`, `LEG`, `END_LEG`, `FROM`, `TO`, `DEPARTURE_TIME`, `ARRIVAL_TIME`, `FUEL`, `SEGMENT`, `END_SEGMENT`, `START`, `END`, `ALTITUDE`, and `WIND`.
- **Identifiers & Codes:** Identifiers (`ID`) are used for flight designators (e.g., `TP1234`), airport IATA/ICAO codes (e.g., `OPO`, `LIS`), and aircraft models. An identifier must begin with an alphabetic character (letter) followed by any sequence of letters or digits.
- **Literals:** The language supports several precise data types:
  - **Date (`DATE`):** Represented in ISO 8601 format: `YYYY-MM-DD`.
  - **Time (`TIME`):** Represented in 24-hour format: `HH:MM`.
  - **Decimal (`REAL`):** Represents floating-point values (e.g., coordinates, fuel amounts, speed). It consists of an optional minus sign (`-`), followed by one or more digits, a decimal point (`.`), and one or more digits.
  - **Integer (`INT`):** Represents whole numbers (e.g., altitude slots, leg numbers, wind direction). It consists of one or more digits.
- **Whitespace & Comments:** Spaces, tabs, and newline characters are considered formatting elements and are simply ignored by the parser (redirected to `skip`). Comments can be added to explain the plan; any text following `//` or `#` until the end of the line is skipped and will not affect the parsing process.

## 3. Informal Syntax Specification
The DSL follows a strict top-down hierarchical structure to declare the flight parameters and its route segments.

- **Flight Block:** The root structure of the program (`prog`). A valid flight plan consists of a flight header declaring the flight identifier and an optional flight type (`TYPE COMMERCIAL` or `TYPE CARGO`), followed by a global departure declaration, a global arrival declaration, and one or more `Leg` blocks.
- **Leg Block (`leg`):** Represents a specific flight leg (or trip) within the flight plan. It includes the departure airport (`FROM`), destination airport (`TO`), departure and arrival times (only time, no date), the planned fuel load (`FUEL`), and one or more `Segment` blocks defining the route. It must be explicitly closed with `END_LEG`.
- **Segment Block (`segment`):** Represents a single route step within a leg. It contains a starting coordinate (`START` with latitude and longitude), an ending coordinate (`END` with latitude and longitude), one or more allowed altitude slots (`ALTITUDE` in feet), and the expected wind condition (`WIND` specifying direction in degrees and speed in knots). It must be explicitly closed with `END_SEGMENT`.

## 4. Examples

### 4.1. Valid Flight Plan
Below is a complete and valid example of a flight plan according to the DSL grammar:

```text
// Ficheiro de exemplo da DSL de Plano de Voo
// Usado nos testes de integração do pipeline ANTLR4
// Formato: FLIGHT → DEPARTURE → ARRIVAL → LEG(s) com SEGMENT(s)

FLIGHT TP1234 TYPE COMMERCIAL
DEPARTURE OPO 2025-12-01 08:30
ARRIVAL LIS 2025-12-01 09:45

LEG 1
  FROM OPO
  TO LIS
  DEPARTURE_TIME 08:30
  ARRIVAL_TIME 09:45
  FUEL 4500.0
  SEGMENT
    START 41.2370 -8.6700
    END 40.2000 -8.2000
    ALTITUDE 35000
    ALTITUDE 36000
    WIND 270 15.0
  END_SEGMENT
  SEGMENT
    START 40.2000 -8.2000
    END 38.7813 -9.1359
    ALTITUDE 35000
    WIND 250 12.5
  END_SEGMENT
END_LEG
```

### 4.2. Invalid Flight Plans

1. **Lexical Error:**
In this example, an unrecognized symbol (`@`) is used before the IATA code, which the lexer cannot match to any valid token rule, causing a lexical analysis failure.

```text
FLIGHT TP1234
DEPARTURE @OPO 2025-12-01 08:30
ARRIVAL LIS 2025-12-01 09:45
```

2. **Syntactic Error:**
In this example, the grammar expects an `END_LEG` token to correctly close the leg block structure, but the input ends abruptly.

```text
FLIGHT TP1234
DEPARTURE OPO 2025-12-01 08:30
ARRIVAL LIS 2025-12-01 09:45

LEG 1
  FROM OPO
  TO LIS
  DEPARTURE_TIME 08:30
  ARRIVAL_TIME 09:45
  FUEL 4500.0
  SEGMENT
    START 41.2370 -8.6700
    END 40.2000 -8.2000
    ALTITUDE 35000
    WIND 270 15.0
  END_SEGMENT
// ERROR: Missing END_LEG keyword here
```

## 5. Extensões implementadas

### 5.1. Bloco `FLIGHT_PROFILE` ✅ implementado

O bloco `FLIGHT_PROFILE` é uma extensão da DSL de Planos de Voo que permite especificar as fases operacionais de um voo: subida (`CLIMB`), cruzeiro (`CRUISE`) e descida (`DESCEND`), cada uma com os seus parâmetros de altitude, velocidade e taxa de descida.

**Estado de implementação:**

- **Análise Léxica:** ✅ Os tokens `FLIGHT_PROFILE`, `CLIMB`, `CRUISE`, `DESCEND`, `SPEED`, `RATE`, `KNOTS` e `M_S` estão definidos na gramática `FlightDSL.g4` e são correctamente reconhecidos pelo Lexer.
- **Análise Sintática:** ✅ As regras `flightProfile`, `climbPhase`, `cruisePhase` e `descendPhase` estão definidas na gramática e validam a estrutura do bloco.
- **Análise Semântica / Persistência:** ✅ O Visitor (`FlightDSLImporterVisitor`) extrai os dados de cada fase (`speed`, `altitude`) e constrói os Value Objects `FlightPhaseProfile` → `FlightProfile`. O perfil completo é injectado no `FlightLeg` via `FlightPlanBuilder.withCurrentLegProfile()` antes de `endLeg()`, ficando persistido na tabela `FLIGHT_LEG` com colunas `climb_*`, `cruise_*`, `descend_*`.
- **Exportação CSV:** ✅ O `FlightPlanCsvExporter` lê o `FlightProfile` de cada `FlightLeg` e gera as linhas Climb/Cruise/Descend do formato CSV consumido pelo simulador C (`scomp/test_extended_final.csv`). Quando um leg não tem `FLIGHT_PROFILE`, o exportador infere as fases a partir dos segmentos (fallback).

**Modelo de domínio envolvido:**

| Classe | Pacote | Papel |
|---|---|---|
| `PhaseSpeed` | `domain` | VO: velocidade em knots (> 0) |
| `PhaseAltitude` | `domain` | VO: altitude em metros (≥ 0) |
| `FlightPhaseProfile` | `domain` | VO: perfil de uma fase (tipo + speed + altitude opcional) |
| `FlightProfile` | `domain` | VO: agrega os 3 perfis de fase (`@Embeddable`) |
| `FlightPlanCsvExporter` | `application` | Serviço de exportação para CSV do simulador C |

**Exemplo de uso válido:**

```text
FLIGHT TP1234 TYPE COMMERCIAL ROUTE TP12
DEPARTURE OPO 2025-12-01 08:30
ARRIVAL LIS 2025-12-01 09:45

LEG 1
  FROM OPO
  TO LIS
  DEPARTURE_TIME 08:30
  ARRIVAL_TIME 09:45
  FUEL 4500.0
  FLIGHT_PROFILE {
    CLIMB { ALTITUDE 5000 M SPEED 250 KNOTS }
    CRUISE { SPEED 450 KNOTS }
    DESCEND { ALTITUDE 1000 M SPEED 200 KNOTS RATE -500 M/S }
  }
  SEGMENT
    START 41.2370 -8.6700
    END 38.7813 -9.1359
    ALTITUDE 35000 WIDTH 5000
    WIND 270 15.0
  END_SEGMENT
END_LEG
```

