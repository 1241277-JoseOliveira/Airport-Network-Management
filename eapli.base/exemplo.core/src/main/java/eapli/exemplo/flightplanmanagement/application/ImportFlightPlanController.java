package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLLexer;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLParser;
import eapli.exemplo.flightplanmanagement.application.antlr.FlightDSLErrorListener;
import eapli.exemplo.flightplanmanagement.application.antlr.FlightDSLImporterVisitor;
import eapli.exemplo.flightplanmanagement.application.antlr.FlightDSLMetricsListener;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.FlightPlanBuilder;
import eapli.exemplo.flightplanmanagement.domain.FlightPlanBuilder;
import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.application.UserSession;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.io.IOException;

/**
 * Controller da camada de aplicação que orquestra a importação de um Plano de Voo
 * a partir de um ficheiro de texto no formato DSL.
 *
 * Este Controller implementa o pipeline completo de um compilador Front-End,
 * conforme ensinado em LPROG (ISEP, Prof. Constantino Martins):
 *
 *   1. ANÁLISE LÉXICA (Lexer) — Lê o ficheiro e separa-o em tokens usando
 *      expressões regulares definidas na gramática FlightDSL.g4.
 *
 *   2. ANÁLISE SINTÁTICA (Parser) — Consome a stream de tokens e valida a
 *      estrutura contra a Gramática Livre de Contexto (CFG), produzindo
 *      uma Parse Tree.
 *
 *   3. ANÁLISE SEMÂNTICA (Visitor) — Percorre a Parse Tree com o padrão Visitor,
 *      extraindo valores, validando semântica (independente e dependente do contexto),
 *      e preenchendo o FlightPlanBuilder.
 *
 *   4. INTEGRAÇÃO NO DOMÍNIO — Constrói o agregado FlightPlan (validando
 *      invariantes) e persiste-o no repositório.
 */
@UseCaseController
public class ImportFlightPlanController {

    private final AuthorizationService authz = AuthzRegistry.authorizationService();
    private final FlightPlanRepository flightPlanRepository =
            PersistenceContext.repositories().flightPlans();
    private final AirportRepository airportRepository =
            PersistenceContext.repositories().airports();

    /**
     * Importa um plano de voo a partir do caminho para um ficheiro DSL.
     *
     * @param filePath caminho absoluto para o ficheiro de texto com a DSL
     * @return o FlightPlan persistido
     * @throws IOException se o ficheiro não existir ou não puder ser lido
     * @throws IllegalArgumentException se houver erros léxicos, sintáticos ou semânticos
     *         (todos acumulados e reportados numa única execução)
     */
    public FlightPlan importFlightPlan(final String filePath, final String aircraftRegStr) throws IOException {
        // Verificação de autorização — apenas Pilotos podem importar planos de voo
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);
        
        UserSession session = authz.session().orElseThrow();
        Username pilotUsername = session.authenticatedUser().username();
        AircraftRegistration aircraftReg = (aircraftRegStr != null && !aircraftRegStr.isEmpty()) ? new AircraftRegistration(aircraftRegStr) : null;
        
        return doImport(filePath, aircraftReg, pilotUsername);
    }

    /**
     * Importa um plano de voo a partir do caminho para um ficheiro DSL,
     * ignorando a verificação do AuthzRegistry (usado por Handlers TCP que
     * já validaram o token e a role).
     */
    public FlightPlan importFlightPlanForTcp(final String filePath, final String aircraftRegStr, final String pilotUsernameStr) throws IOException {
        AircraftRegistration aircraftReg = (aircraftRegStr != null && !aircraftRegStr.isEmpty()) ? new AircraftRegistration(aircraftRegStr) : null;
        Username pilotUsername = (pilotUsernameStr != null && !pilotUsernameStr.isEmpty()) ? Username.valueOf(pilotUsernameStr) : null;
        return doImport(filePath, aircraftReg, pilotUsername);
    }

    private FlightPlan doImport(final String filePath, AircraftRegistration aircraftReg, Username pilotUsername) throws IOException {
        // ====================================================================
        // PASSO 1: ANÁLISE LÉXICA
        // Instanciar o CharStream a partir do ficheiro de texto.
        // O Lexer aplica as expressões regulares da gramática para tokenizar o input.
        // ====================================================================
        CharStream input = CharStreams.fromFileName(filePath);
        FlightDSLLexer lexer = new FlightDSLLexer(input);

        // Remover os ErrorListeners por defeito (ConsoleErrorListener) e registar
        // o FlightDSLErrorListener acumulador — acumula TODOS os erros léxicos/sintáticos
        // antes de reportar, garantindo consistência com a validação semântica.
        // (CORRECÇÃO 3: substituído ThrowingErrorListener por FlightDSLErrorListener)
        FlightDSLErrorListener syntaxErrorListener = new FlightDSLErrorListener();
        lexer.removeErrorListeners();
        lexer.addErrorListener(syntaxErrorListener);

        // ====================================================================
        // PASSO 2: ANÁLISE SINTÁTICA
        // Instanciar a CommonTokenStream (buffer de tokens para o Parser).
        // O Parser constrói a Parse Tree validando a CFG (LL(*) parsing).
        // ====================================================================
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FlightDSLParser parser = new FlightDSLParser(tokens);

        // Partilhar o mesmo listener acumulador entre Lexer e Parser.
        parser.removeErrorListeners();
        parser.addErrorListener(syntaxErrorListener);

        // Invocar a regra de produção inicial (axioma) para gerar a Parse Tree.
        // O FlightDSLErrorListener acumula erros em vez de lançar imediatamente.
        ParseTree tree = parser.prog();

        // Verificar erros léxicos/sintáticos acumulados e abortar com mensagem completa.
        if (syntaxErrorListener.hasErrors()) {
            String syntaxErrors = String.join("\n", syntaxErrorListener.getErrors());
            throw new IllegalArgumentException("A importação falhou devido a erros léxicos/sintáticos:\n" + syntaxErrors);
        }

        // ====================================================================
        // PASSO 3: ANÁLISE SEMÂNTICA
        // Instanciar o Visitor e percorrer a Parse Tree.
        // O Visitor implementa "atributos sintetizados" preenchendo o Builder.
        // ====================================================================
        FlightDSLImporterVisitor visitor = new FlightDSLImporterVisitor(airportRepository);
        FlightPlanBuilder builder = visitor.visit(tree);
        
        // Inject operational data
        builder.withAircraft(aircraftReg);
        builder.withPilot(pilotUsername);

        // ====================================================================
        // PASSO 3.5: INTEGRAÇÃO DO LISTENER (Requisito LPROG)
        // Percorrer a Parse Tree com um Listener para extrair métricas.
        // ====================================================================
        ParseTreeWalker walker = new ParseTreeWalker();
        FlightDSLMetricsListener metricsListener = new FlightDSLMetricsListener();
        walker.walk(metricsListener, tree);
        metricsListener.printMetrics();

        // Validação de Erros Semânticos: Se existirem, abortar a importação
        if (visitor.hasSemanticErrors()) {
            String errorMessage = String.join("\n", visitor.getSemanticErrors());
            throw new IllegalArgumentException("A importação falhou devido a erros semânticos:\n" + errorMessage);
        }

        // ====================================================================
        // PASSO 4: INTEGRAÇÃO NO DOMÍNIO
        // Construir o agregado FlightPlan (valida invariantes de continuidade)
        // e persistir no repositório.
        // ====================================================================

        // CORRECÇÃO 1 — Verificação de unicidade do designador de voo.
        // O repositório usa Long como chave (ID gerado), pelo que containsOfIdentity(Long)
        // não é aplicável para pesquisa por designador. Utilizamos findAll() com stream
        // filter, o único mecanismo disponível sem adicionar métodos ao repositório.
        // Nota: A verificação ocorre ANTES do build() para produzir uma mensagem semântica
        // formatada com linha/coluna (fixa em Line 1, Col 8 — posição do token designador
        // na gramática: FLIGHT <designator>).
        if (builder.getFlightDesignator() != null) {
            final String designatorValue = builder.getFlightDesignator().value();
            boolean exists = false;
            for (FlightPlan existing : flightPlanRepository.findAll()) {
                if (existing.flightDesignator().value().equalsIgnoreCase(designatorValue)) {
                    exists = true;
                    break;
                }
            }
            if (exists) {
                throw new IllegalArgumentException(
                        "[Semantic Error] Line 1, Column 8: Flight designator '" + designatorValue + "' already exists in the system.");
            }
        }

        FlightPlan flightPlan = builder.build();
        return flightPlanRepository.save(flightPlan);
    }
}
