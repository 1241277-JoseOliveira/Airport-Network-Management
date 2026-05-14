/**
 * FlightDSL.g4 — Gramática Combinada (Lexer + Parser) para a DSL de Planos de Voo.
 *
 * Implementação:
 * - Análise Léxica: Expressões Regulares para tokenização (REAL, INT, DATE, TIME, ID).
 * - Análise Sintática: Gramática Livre de Contexto (CFG) compatível com LL(*),
 *   sem ambiguidades, que produz uma Parse Tree.
 * - Labels nas produções (ex: designator=ID, lat=REAL) para facilitar a extração
 *   de atributos sintetizados no Visitor.
 *
 * O Lexer redireciona whitespace e comentários para -> skip, removendo-os
 * da stream de tokens antes da análise sintática.
 */
grammar FlightDSL;

// ============================================================================
// REGRAS SINTÁTICAS (Parser Rules) — Gramática Livre de Contexto (CFG)
// ============================================================================

/**
 * Regra raiz (axioma da gramática).
 * Um programa válido é composto por: cabeçalho do voo, partida, chegada, e 1..N legs.
 * EOF garante que todo o input é consumido — se sobrar texto, o parser reporta erro.
 */
prog
    : flightHeader
      departureDecl
      arrivalDecl
      leg+
      EOF
    ;

/**
 * Cabeçalho do voo — identifica o voo pelo seu designador único.
 * Exemplo: FLIGHT TAP1234
 */
flightHeader
    : FLIGHT designator=ID flightTypeDecl routeDecl
    ;

/**
 * Declaração do tipo de voo (ex: TYPE regular).
 * A validação das strings suportadas ocorre na árvore semântica em Java.
 */
flightTypeDecl
    : TYPE type=ID
    ;

/**
 * Declaração da Rota do Voo (ex: ROUTE TP12).
 */
routeDecl
    : ROUTE route=ID
    ;

/**
 * Declaração de partida global do plano de voo.
 * Exemplo: DEPARTURE OPO 2025-12-01 08:30
 */
departureDecl
    : DEPARTURE airport=ID date=DATE time=TIME
    ;

/**
 * Declaração de chegada global do plano de voo.
 * Exemplo: ARRIVAL LIS 2025-12-01 09:30
 */
arrivalDecl
    : ARRIVAL airport=ID date=DATE time=TIME
    ;

/**
 * Um trecho (leg) do voo. Contém informações de partida/chegada do leg,
 * carga de combustível, e 1..N segmentos de rota.
 * Exemplo:
 *   LEG 1
 *     FROM OPO
 *     TO LIS
 *     DEPARTURE_TIME 08:30
 *     ARRIVAL_TIME 09:30
 *     FUEL 5000.0
 *     SEGMENT ... END_SEGMENT
 *   END_LEG
 */
leg
    : LEG number=INT
      fromDecl
      toDecl
      departureTimeDecl
      arrivalTimeDecl
      fuelDecl
      flightProfile?
      segment+
      END_LEG
    ;

/**
 * Aeroporto de origem do leg.
 */
fromDecl
    : FROM airport=ID
    ;

/**
 * Aeroporto de destino do leg.
 */
toDecl
    : TO airport=ID
    ;

/**
 * Hora de partida do leg (apenas hora, sem data).
 */
departureTimeDecl
    : DEPARTURE_TIME time=TIME
    ;

/**
 * Hora de chegada do leg (apenas hora, sem data).
 */
arrivalTimeDecl
    : ARRIVAL_TIME time=TIME
    ;

/**
 * Carga de combustível do leg em quilogramas.
 * Exemplo: FUEL 5000.0
 */
fuelDecl
    : FUEL amount=REAL (KG)?
    ;

/**
 * Perfil de voo (opcional) que detalha as fases de subida, cruzeiro e descida.
 */
flightProfile
    : FLIGHT_PROFILE '{' climbPhase? cruisePhase? descendPhase? '}'
    ;

climbPhase
    : CLIMB '{' ALTITUDE alt=INT M? SPEED spd=INT KNOTS? '}'
    ;

cruisePhase
    : CRUISE '{' SPEED spd=INT KNOTS? '}'
    ;

descendPhase
    : DESCEND '{' ALTITUDE alt=INT M? SPEED spd=INT KNOTS? RATE sign='-'? rate=INT M_S? '}'
    ;

/**
 * Um segmento de rota dentro de um leg.
 * Contém coordenada inicial (START), coordenada final (END),
 * 1..N slots de altitude, e condição de vento.
 * Exemplo:
 *   SEGMENT
 *     START 41.2370 -8.6700
 *     END 39.5000 -8.0000
 *     ALTITUDE 35000
 *     ALTITUDE 36000
 *     WIND 270 15.0
 *   END_SEGMENT
 */
segment
    : SEGMENT
      startCoord
      endCoord
      altitudeSlot+
      windDecl
      END_SEGMENT
    ;

/**
 * Coordenada inicial do segmento (latitude, longitude).
 */
startCoord
    : START lat=REAL lon=REAL
    ;

/**
 * Coordenada final do segmento (latitude, longitude).
 */
endCoord
    : END lat=REAL lon=REAL
    ;

/**
 * Slot de altitude permitido no segmento (em pés) e sua respetiva largura (width).
 * Pode haver vários slots por segmento.
 * Exemplo: ALTITUDE 35000 WIDTH 5000
 */
altitudeSlot
    : ALTITUDE level=INT WIDTH width=INT
    ;

/**
 * Condição de vento no segmento: direção (graus) e velocidade (nós).
 * Exemplo: WIND 270 15.0
 */
windDecl
    : WIND direction=INT speed=REAL
    ;

// ============================================================================
// REGRAS LÉXICAS (Lexer Rules) — Expressões Regulares
// ============================================================================

// --- Palavras Reservadas (Keywords) ---
// Definidas ANTES das regras genéricas para terem prioridade no matching.
FLIGHT          : 'FLIGHT' ;
DEPARTURE       : 'DEPARTURE' ;
ARRIVAL         : 'ARRIVAL' ;
LEG             : 'LEG' ;
END_LEG         : 'END_LEG' ;
FROM            : 'FROM' ;
TO              : 'TO' ;
DEPARTURE_TIME  : 'DEPARTURE_TIME' ;
ARRIVAL_TIME    : 'ARRIVAL_TIME' ;
FUEL            : 'FUEL' ;
SEGMENT         : 'SEGMENT' ;
END_SEGMENT     : 'END_SEGMENT' ;
START           : 'START' ;
END             : 'END' ;
ALTITUDE        : 'ALTITUDE' ;
WIND            : 'WIND' ;
FLIGHT_PROFILE  : 'FLIGHT_PROFILE' ;
CLIMB           : 'CLIMB' ;
CRUISE          : 'CRUISE' ;
DESCEND         : 'DESCEND' ;
RATE            : 'RATE' ;
SPEED           : 'SPEED' ;
TYPE            : 'TYPE' ;
ROUTE           : 'ROUTE' ;
WIDTH           : 'WIDTH' ;

// --- Unidades ---
KG              : [kK][gG] ;
M               : [mM] ;
KNOTS           : [kK][nN][oO][tT][sS] ;
M_S             : [mM]'/'[sS] ;

// --- Literais Compostos ---

/**
 * Data no formato ISO 8601: YYYY-MM-DD.
 * Expressão Regular: 4 dígitos, hífen, 2 dígitos, hífen, 2 dígitos.
 */
DATE : [0-9][0-9][0-9][0-9] '-' [0-9][0-9] '-' [0-9][0-9] ;

/**
 * Hora no formato HH:MM (24h).
 * Expressão Regular: 2 dígitos, dois pontos, 2 dígitos.
 */
TIME : [0-9][0-9] ':' [0-9][0-9] ;

/**
 * Número real (com parte decimal obrigatória).
 * Suporta sinal negativo para coordenadas (ex: -8.6700).
 * Expressão Regular: sinal opcional, 1+ dígitos, ponto, 1+ dígitos.
 */
REAL : '-'? [0-9]+ '.' [0-9]+ ;

/**
 * Número inteiro (sem parte decimal).
 * Expressão Regular: 1+ dígitos.
 */
INT : [0-9]+ ;

/**
 * Identificador alfanumérico genérico.
 * Usado para designadores de voo (TAP1234), códigos IATA (OPO),
 * e modelos de aeronave (A320).
 * Expressão Regular: começa por letra, seguido de letras ou dígitos.
 * NOTA: Definido DEPOIS das keywords para que FLIGHT, DEPARTURE, etc.
 * sejam reconhecidos como tokens específicos e não como ID genéricos.
 */
ID : [a-zA-Z][a-zA-Z0-9]* ;

// --- Caracteres a Ignorar (Redireccionados para skip) ---

/**
 * Whitespace: espaços, tabs, newlines e carriage returns.
 * Conforme a teoria de LPROG, estes caracteres são "inúteis" para a
 * análise sintática e são eliminados na fase léxica.
 */
WS : [ \t\r\n]+ -> skip ;

/**
 * Comentários de linha (começam por // ou #).
 * Redireccionados para skip — não chegam ao Parser.
 */
LINE_COMMENT : ('//' | '#') ~[\r\n]* -> skip ;
