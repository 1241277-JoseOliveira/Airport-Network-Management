# US083 - Core Flight DSL Specification

## 1. Introduction
The Core Flight Domain Specific Language (DSL) is designed to facilitate the importation of flight plans into the AlSafe system in a human-readable and highly structured format. By providing a clear syntax and specific vocabulary tailored to aviation, this DSL enables domain experts to define flight schedules, routes, and operational parameters reliably and unambiguously.

O motor da DSL é suportado pela framework **ANTLR4**, e a extração dos dados decorre através do padrão de desenho **Visitor** (`FlightDSLImporterVisitor`), permitindo a acumulação de atributos sintetizados e a separação total entre a especificação da gramática e a lógica de persistência e negócio.

## 2. Informal Lexical Specification
The language's lexical elements define the fundamental building blocks (tokens) used to construct a flight plan.

- **Keywords:** O Lexer do ANTLR tem palavras reservadas que estruturam o plano. As keywords oficiais implementadas no Lexer são: `FLIGHT`, `DEPARTURE`, `ARRIVAL`, `LEG`, `END_LEG`, `FROM`, `TO`, `DEPARTURE_TIME`, `ARRIVAL_TIME`, `FUEL`, `SEGMENT`, `END_SEGMENT`, `START`, `END`, `ALTITUDE`, `WIDTH`, `WIND`, `FLIGHT_PROFILE`, `CLIMB`, `CRUISE`, `DESCEND`, `RATE`, `SPEED`, `TYPE` e `ROUTE`.
- **Identifiers & Codes:** Identifiers (`ID`) are used for flight designators (e.g., `TP1234`), airport IATA/ICAO codes (e.g., `OPO`, `LIS`), aircraft models, and flight types (`COMMERCIAL`, `CARGO`, `REGULAR`). *Nota técnica: os tipos de voo não são keywords fixas no Lexer, mas sim processados como `ID` genéricos e posteriormente validados nas regras semânticas do Java.*
- **Literals:** The language supports several precise data types:
  - **Date (`DATE`):** Represented in ISO 8601 format: `YYYY-MM-DD`.
  - **Time (`TIME`):** Represented in 24-hour format: `HH:MM`.
  - **Decimal (`REAL`):** Represents floating-point values (e.g., coordinates, fuel amounts, speed). Consists of an optional minus sign (`-`), followed by one or more digits, a decimal point (`.`), and one or more digits.
  - **Integer (`INT`):** Represents whole numbers (e.g., altitude slots, leg numbers, wind direction).
- **Whitespace & Comments:** Spaces, tabs, and newline characters são ignorados pelo parser (redirecionados para `-> skip` no Lexer). Comentários de linha iniciados por `//` ou `#` também são ignorados.

## 3. Informal Syntax Specification
The DSL follows a strict top-down hierarchical structure (Context-Free Grammar).

- **Flight Block:** The root structure of the program (`prog`). A valid flight plan consists of a flight header declaring the flight identifier and an optional flight type and route, followed by a global departure declaration, a global arrival declaration, and one or more `Leg` blocks.
- **Leg Block (`leg`):** Represents a specific flight leg. Includes the departure airport (`FROM`), destination airport (`TO`), departure and arrival times, the planned fuel load (`FUEL`), an optional `FLIGHT_PROFILE`, and one or more `Segment` blocks. Must be explicitly closed with `END_LEG`.
- **Segment Block (`segment`):** Represents a single route step within a leg. Contains a starting coordinate (`START`), an ending coordinate (`END`), one or more allowed altitude slots (que agora exigem nível de `ALTITUDE` em pés e `WIDTH` em metros, ex: `ALTITUDE 35000 WIDTH 5000`), and wind conditions (`WIND` com direção em graus e velocidade em nós). Explicitly closed with `END_SEGMENT`.

## 4. Análise Semântica (Semantic Validations)
Enquanto a Gramática LL(*) garante que a sintaxe está bem formada, as restrições lógicas e do domínio de negócio são validadas pelo `FlightDSLImporterVisitor` (Visitor Pattern) durante a travessia da *Parse Tree*.

### 4.1. Semântica Independente do Contexto
Regras validadas localmente sem necessidade de consultar sistemas externos:
- **Parse de Tipos e Datas:** Verifica se datas (ex: `2025-02-30`) e horas (ex: `25:00`) existem na realidade, usando o `LocalDateTime` do Java.
- **Domínio e Constraints:** Verifica se o número do `Leg` é maior que 0. Verifica se as coordenadas estão dentro dos limites globais (-90 a 90; -180 a 180).
- **Enums de Identificadores:** Valida se o `type` de voo (apanhado no Lexer como um `ID` genérico) corresponde exatamente aos valores mapeados no sistema (`REGULAR`, `COMMERCIAL`, `CARGO`).

### 4.2. Semântica Dependente do Contexto
Regras que exigem conhecimento do estado atual da Base de Dados da aplicação:
- **Existência de Aeroportos:** Sempre que a DSL declara um aeroporto em `DEPARTURE`, `ARRIVAL`, `FROM` ou `TO`, o *Visitor* injeta uma query no `AirportRepository`. Se o código IATA inserido (ex: `ZZZ`) não existir fisicamente na base de dados, é gerado e adicionado à lista um Erro Semântico impeditivo, abortando a persistência do plano.

## 5. Examples

### 5.1. Valid Flight Plan

```text
// Ficheiro de exemplo da DSL de Plano de Voo
FLIGHT TP1234 TYPE COMMERCIAL ROUTE TP12
DEPARTURE OPO 2025-12-01 08:30
ARRIVAL LIS 2025-12-01 09:45

LEG 1
  FROM OPO
  TO LIS
  DEPARTURE_TIME 08:30
  ARRIVAL_TIME 09:45
  FUEL 4500.0 KG
  SEGMENT
    START 41.2370 -8.6700
    END 40.2000 -8.2000
    ALTITUDE 35000 WIDTH 5000
    ALTITUDE 36000 WIDTH 5000
    WIND 270 15.0
  END_SEGMENT
END_LEG
```

### 5.2. Invalid Flight Plans

1. **Lexical Error:** Carácter desconhecido (`@`) a anteceder um IATA code.
```text
FLIGHT TP1234
DEPARTURE @OPO 2025-12-01 08:30
```

2. **Syntactic Error:** Falta de encerramento do bloco (ausência de `END_LEG`).
```text
LEG 1
  FROM OPO
  ...
  SEGMENT
    ...
  END_SEGMENT
// ERROR: Missing END_LEG keyword here
```

3. **Semantic Error:** O ficheiro tem a sintaxe 100% perfeita, mas o IATA code não existe na Base de Dados, sendo bloqueado pelo Visitor na Análise Dependente do Contexto.
```text
FLIGHT TP1234
DEPARTURE ZZZZ 2025-12-01 08:30
```

## 6. Extensões implementadas

### 6.1. Bloco `FLIGHT_PROFILE` ✅ implementado

O bloco `FLIGHT_PROFILE` é uma extensão opcional da DSL de Planos de Voo que permite especificar as fases operacionais de um voo: subida (`CLIMB`), cruzeiro (`CRUISE`) e descida (`DESCEND`), cada uma com os seus parâmetros de altitude, velocidade e taxa de descida.

**Estado de implementação:**

- **Análise Léxica e Sintática:** ✅ Tokens como `FLIGHT_PROFILE`, `CLIMB`, `CRUISE`, `SPEED` e `DESCEND` definidos e regras correspondentes na gramática suportam blocos aninhados (`{}`).
- **Análise Semântica / Persistência:** ✅ O Visitor extrai os dados de cada fase e constrói Value Objects de Domínio (`FlightPhaseProfile` → `FlightProfile`). O perfil completo é injetado no `FlightLeg` e persistido em base de dados com as respetivas colunas.
- **Exportação CSV:** ✅ O `FlightPlanCsvExporter` lê o perfil e gera as linhas do simulador C. Quando o perfil é omitido no `.txt`, o exportador entra num modo de fallback inferindo as características físicas pelas altitudes dos segmentos.

**Exemplo de uso válido com Perfil:**
```text
  ...
  FLIGHT_PROFILE {
    CLIMB { ALTITUDE 5000 M SPEED 250 KNOTS }
    CRUISE { SPEED 450 KNOTS }
    DESCEND { ALTITUDE 1000 M SPEED 200 KNOTS RATE -500 M/S }
  }
  ...
```

