# US121 — Importação de Plano de Voo a partir de Ficheiro DSL

## Análise

A US121 permite a um utilizador com o papel `PILOT` importar um plano de voo a partir de um ficheiro de texto no formato Flight DSL. O processo segue o pipeline clássico de um compilador front-end: o ficheiro é lido como um `CharStream` e entregue ao `FlightDSLLexer`, que o tokeniza aplicando as expressões regulares da gramática `FlightDSL.g4`. Os tokens são consumidos pelo `FlightDSLParser`, que valida a estrutura contra a Gramática Livre de Contexto e produz uma Parse Tree. O `FlightDSLImporterVisitor` percorre a Parse Tree em profundidade, extraindo valores, validando semântica (independente e dependente do contexto), e preenchendo o `FlightPlanBuilder`. Em paralelo, o `FlightDSLMetricsListener` percorre a mesma Parse Tree via `ParseTreeWalker` para extrair métricas estruturais. Se existirem erros (léxicos, sintáticos ou semânticos), a importação é abortada e todos os erros são reportados numa única mensagem. Se o plano for válido e o designador único, o `FlightPlanBuilder.build()` constrói o agregado `FlightPlan` (validando invariantes de domínio) e persiste-o via `FlightPlanRepository`.

## Design

| Classe | Pacote | Papel |
|---|---|---|
| `ImportFlightPlanController` | `application` | Orquestra o pipeline completo; ponto de entrada do caso de uso; verifica autorização (`PILOT`) e unicidade do designador |
| `FlightDSLLexer` | `antlr` (gerado) | Análise léxica — tokeniza o input aplicando as regras léxicas da gramática |
| `FlightDSLParser` | `antlr` (gerado) | Análise sintática — valida a CFG e produz a Parse Tree |
| `FlightDSLImporterVisitor` | `application.antlr` | Análise semântica — percorre a Parse Tree com o padrão Visitor; acumula erros com linha e coluna; preenche o Builder |
| `FlightDSLMetricsListener` | `application.antlr` | Listener de métricas — percorre a Parse Tree com `ParseTreeWalker`; conta legs e segmentos |
| `FlightDSLErrorListener` | `application.antlr` | Acumula erros léxicos/sintáticos com linha e coluna; usado pelo Lexer e pelo Parser em produção |
| `ThrowingErrorListener` | `application.antlr` | Alternativa fail-fast; disponível para uso em testes que requeiram parar no primeiro erro |
| `FlightPlanBuilder` | `domain` | Builder incremental — acumula o estado durante a travessia do Visitor; produz o `FlightPlan` via `build()` |
| `FlightPlanRepository` | `repositories` | Interface de repositório — persiste e consulta agregados `FlightPlan`; implementações JPA e InMemory disponíveis |

## Acceptance Criteria

### AC1 — O ficheiro deve estar em conformidade com o Flight DSL

**Como está satisfeito:** A gramática `FlightDSL.g4` define a sintaxe completa da DSL. O `FlightDSLParser` valida estruturalmente qualquer ficheiro fornecido, incluindo a presença obrigatória de `FLIGHT`, `DEPARTURE`, `ARRIVAL`, e pelo menos um `LEG` com pelo menos um `SEGMENT`. Ficheiros não conformes são rejeitados na fase sintática.

### AC2 — O ficheiro deve ser validado através de análise léxica, sintáctica e semântica

**Como está satisfeito:**
- **Léxica:** `FlightDSLLexer` tokeniza o input; caracteres não reconhecidos são reportados pelo `FlightDSLErrorListener`.
- **Sintáctica:** `FlightDSLParser` valida a Gramática Livre de Contexto LL(*); estruturas inválidas (ex: `END_LEG` em falta) são reportadas.
- **Semântica:** `FlightDSLImporterVisitor` valida tipo de voo, existência de aeroportos na BD, formatos de data/hora, coordenadas, combustível positivo, e invariantes multi-leg (continuidade espacial e temporal, unicidade de aeroportos, designador único).

### AC3 — Ficheiros inválidos devem produzir mensagens de erro com linha e coluna

**Como está satisfeito:** O `FlightDSLErrorListener` formata `"[Syntax/Lexical Error] Line %d, Column %d: %s"`. O `FlightDSLImporterVisitor.addError()` formata `"[Semantic Error] Line %d, Column %d: %s"`. Todos os erros são acumulados e lançados numa única `IllegalArgumentException` com a lista completa.

### AC4 — Apenas planos válidos podem ser importados e usados pelo sistema

**Como está satisfeito:** O controller aborta com excepção se houver qualquer erro léxico, sintático ou semântico antes de invocar `flightPlanRepository.save()`. O agregado `FlightPlan` valida adicionalmente as invariantes de domínio no seu construtor. O resultado persistido tem status `DRAFT` e partilha o mesmo repositório JPA que os planos criados por outros meios.

## Testes

### Ficheiros de teste (src/test/java)

| Ficheiro | Descrição |
|---|---|
| `flightplanmanagement/application/antlr/FlightDSLParserTest.java` | 10 testes de integração do pipeline completo: DSL válida, múltiplos segmentos, FLIGHT_PROFILE, erros léxicos, erros sintáticos, erros semânticos (aeroporto inexistente, coordenadas inválidas), comentários, e códigos ICAO de 4 letras |
| `flightplanmanagement/application/antlr/FlightDSLSemanticValidationTest.java` | 1 teste que verifica acumulação de 4 erros semânticos numa única execução e que as mensagens contêm referência à linha |
| `flightplanmanagement/application/antlr/FlightDSLErrorListenerTest.java` | 2 testes do listener de erros léxicos/sintáticos |
| `flightplanmanagement/application/ImportFlightPlanControllerTest.java` | 4 testes do controller: importação válida com verificação de `save()`, rejeição sintática, rejeição por designador duplicado ("already exists"), e rejeição por erros semânticos com tag `[Semantic Error]` |
| `flightplanmanagement/domain/FlightPlanTest.java` | 15 testes das invariantes do agregado `FlightPlan` e das suas entidades locais |

### Ficheiros de recursos (src/test/resources)

| Ficheiro | Tipo | Descrição |
|---|---|---|
| `sample_flight_plan.txt` | ✅ Válido | Plano de voo completo com 2 segmentos; usado como referência principal |
| `us083_advanced_flight_profile.txt` | ✅ Válido | Plano com bloco `FLIGHT_PROFILE` (extensão sintática validada) |
| `us121_icao_airport_codes.txt` | ✅ Válido | Plano com códigos ICAO de 4 letras (LPPR/LPPT); valida suporte a 3-4 letras em `IataCode` |
| `us083_lexical_error.txt` | ❌ Inválido | Erro léxico — símbolo `@` não reconhecido pelo Lexer |
| `us083_syntactic_error.txt` | ❌ Inválido | Erro sintático — `END_LEG` em falta |
| `us083_multiple_semantic_errors.txt` | ❌ Inválido | 4 erros semânticos acumulados — aeroportos inexistentes (`XXX`, `YYY`) |
