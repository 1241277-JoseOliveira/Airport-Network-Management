package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLLexer;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLParser;
import eapli.exemplo.flightplanmanagement.application.antlr.FlightDSLImporterVisitor;
import eapli.exemplo.flightplanmanagement.application.antlr.ThrowingErrorListener;
import eapli.exemplo.flightplanmanagement.application.antlr.FlightDSLMetricsListener;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.FlightPlanBuilder;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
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
     * @throws org.antlr.v4.runtime.misc.ParseCancellationException se houver
     *         erros léxicos ou sintáticos no ficheiro
     * @throws IllegalArgumentException se houver erros semânticos
     */
    public FlightPlan importFlightPlan(final String filePath) throws IOException {

        // Verificação de autorização — apenas Pilotos podem importar planos de voo
        authz.ensureAuthenticatedUserHasAnyOf(AlSafeRoles.PILOT);

        // ====================================================================
        // PASSO 1: ANÁLISE LÉXICA
        // Instanciar o CharStream a partir do ficheiro de texto.
        // O Lexer aplica as expressões regulares da gramática para tokenizar o input.
        // ====================================================================
        CharStream input = CharStreams.fromFileName(filePath);
        FlightDSLLexer lexer = new FlightDSLLexer(input);

        // Remover os ErrorListeners por defeito (ConsoleErrorListener) e
        // registar o nosso ThrowingErrorListener customizado.
        lexer.removeErrorListeners();
        lexer.addErrorListener(ThrowingErrorListener.INSTANCE);

        // ====================================================================
        // PASSO 2: ANÁLISE SINTÁTICA
        // Instanciar a CommonTokenStream (buffer de tokens para o Parser).
        // O Parser constrói a Parse Tree validando a CFG (LL(*) parsing).
        // ====================================================================
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FlightDSLParser parser = new FlightDSLParser(tokens);

        // Remover os ErrorListeners por defeito e registar o customizado.
        parser.removeErrorListeners();
        parser.addErrorListener(ThrowingErrorListener.INSTANCE);

        // Invocar a regra de produção inicial (axioma) para gerar a Parse Tree.
        // Se a CFG não aceitar o input, o ThrowingErrorListener lança exceção.
        ParseTree tree = parser.prog();

        // ====================================================================
        // PASSO 3: ANÁLISE SEMÂNTICA
        // Instanciar o Visitor e percorrer a Parse Tree.
        // O Visitor implementa "atributos sintetizados" preenchendo o Builder.
        // ====================================================================
        FlightDSLImporterVisitor visitor = new FlightDSLImporterVisitor(airportRepository);
        FlightPlanBuilder builder = visitor.visit(tree);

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
        FlightPlan flightPlan = builder.build();
        return flightPlanRepository.save(flightPlan);
    }
}
