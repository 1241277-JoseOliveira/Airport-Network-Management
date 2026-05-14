package eapli.exemplo.flightplanmanagement.application.antlr;

import eapli.exemplo.flightplanmanagement.antlr.FlightDSLBaseListener;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLParser;

/**
 * Listener para a DSL de Planos de Voo.
 * 
 * Conceito LPROG: Este Listener percorre a Parse Tree gerada pelo Parser
 * (usando o ParseTreeWalker) e extrai métricas básicas do ficheiro sem
 * necessitar de modificar o Domínio ou utilizar atributos sintetizados.
 * É utilizado primariamente para validação estrutural passiva e logging.
 */
public class FlightDSLMetricsListener extends FlightDSLBaseListener {

    private int totalLegs = 0;
    private int totalSegments = 0;

    @Override
    public void enterLeg(FlightDSLParser.LegContext ctx) {
        totalLegs++;
    }

    @Override
    public void enterSegment(FlightDSLParser.SegmentContext ctx) {
        totalSegments++;
    }

    public int getTotalLegs() {
        return totalLegs;
    }

    public int getTotalSegments() {
        return totalSegments;
    }

    public void printMetrics() {
        System.out.println("=== Métricas do Ficheiro DSL ===");
        System.out.println("Total de Legs encontrados: " + totalLegs);
        System.out.println("Total de Segmentos de rota: " + totalSegments);
        System.out.println("================================");
    }
}
