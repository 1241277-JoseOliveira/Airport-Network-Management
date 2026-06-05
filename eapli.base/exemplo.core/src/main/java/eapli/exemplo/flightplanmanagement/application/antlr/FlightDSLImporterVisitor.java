package eapli.exemplo.flightplanmanagement.application.antlr;

import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLBaseVisitor;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLParser;
import eapli.exemplo.flightplanmanagement.domain.*;
import org.antlr.v4.runtime.ParserRuleContext;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * Visitor para Análise Semântica da DSL de Planos de Voo.
 *
 * Conceito LPROG: Em vez de injetar ações semânticas na gramática .g4,
 * utilizamos o padrão Visitor (separação limpa entre gramática e lógica).
 * O Visitor percorre a Parse Tree em profundidade (depth-first), extraindo
 * tokens, validando semântica e populando o FlightPlanBuilder
 * (implementação de "atributos sintetizados").
 */
public class FlightDSLImporterVisitor extends FlightDSLBaseVisitor<FlightPlanBuilder> {

    private static final Logger LOGGER = Logger.getLogger(FlightDSLImporterVisitor.class.getName());

    private final FlightPlanBuilder builder = new FlightPlanBuilder();
    private final AirportRepository airportRepository;
    private LocalDate globalDepartureDate;
    
    private final List<String> semanticErrors = new ArrayList<>();

    public FlightDSLImporterVisitor(final AirportRepository airportRepository) {
        this.airportRepository = airportRepository;
    }

    public List<String> getSemanticErrors() {
        return semanticErrors;
    }

    public boolean hasSemanticErrors() {
        return !semanticErrors.isEmpty();
    }

    private void addError(ParserRuleContext ctx, String message) {
        int line = ctx.start.getLine();
        int col = ctx.start.getCharPositionInLine();
        semanticErrors.add(String.format("[Semantic Error] Line %d, Column %d: %s", line, col, message));
    }

    @Override
    public FlightPlanBuilder visitProg(FlightDSLParser.ProgContext ctx) {
        // Descida recursiva da Parse Tree — visita todos os filhos
        visitChildren(ctx);
        return builder;
    }

    @Override
    public FlightPlanBuilder visitFlightHeader(FlightDSLParser.FlightHeaderContext ctx) {
        // Atributo sintetizado: extração do designador de voo
        String designatorText = ctx.designator.getText();
        try {
            builder.withFlightDesignator(new FlightDesignator(designatorText));
        } catch (IllegalArgumentException e) {
            addError(ctx, "Erro semântico no designador de voo '" + designatorText + "': " + e.getMessage());
        }
        
        if (ctx.flightTypeDecl() != null) {
            var typeToken = ctx.flightTypeDecl().type;
            if (typeToken != null) {
                String typeText = typeToken.getText().toUpperCase();
                try {
                    builder.withFlightType(FlightType.valueOf(typeText));
                } catch (IllegalArgumentException e) {
                    addError(ctx.flightTypeDecl(), "Erro semântico: tipo de voo '" + typeText + "' não reconhecido. Tipos válidos: REGULAR, COMMERCIAL, CARGO.");
                }
            } else {
                addError(ctx.flightTypeDecl(), "Erro semântico: valor do tipo de voo em falta após TYPE.");
            }
        }
        
        if (ctx.routeDecl() != null) {
            String routeText = ctx.routeDecl().route.getText();
            try {
                builder.withRoute(new RouteDesignator(routeText));
            } catch (IllegalArgumentException e) {
                addError(ctx.routeDecl(), "Erro semântico na rota: " + e.getMessage());
            }
        }
        return builder;
    }

    @Override
    public FlightPlanBuilder visitDepartureDecl(FlightDSLParser.DepartureDeclContext ctx) {
        // Análise Semântica dependente do contexto: verificar aeroporto na BD
        IataCode airport = validarAeroportoExiste(ctx.airport.getText(), ctx);
        if (airport != null) {
            builder.withGlobalDeparture(airport);
        }
        // Análise Semântica independente do contexto: parsing data/hora
        this.globalDepartureDate = parseDateSemantic(ctx.date.getText(), ctx);
        parseTimeSemantic(ctx.time.getText(), ctx);
        return builder;
    }

    @Override
    public FlightPlanBuilder visitArrivalDecl(FlightDSLParser.ArrivalDeclContext ctx) {
        IataCode airport = validarAeroportoExiste(ctx.airport.getText(), ctx);
        if (airport != null) {
            builder.withGlobalArrival(airport);
        }
        parseDateSemantic(ctx.date.getText(), ctx);
        parseTimeSemantic(ctx.time.getText(), ctx);
        return builder;
    }

    @Override
    public FlightPlanBuilder visitLeg(FlightDSLParser.LegContext ctx) {
        // Aqui é feito o lookahead de tokens: o Parser já validou LEG INT ... END_LEG
        int legNumber = Integer.parseInt(ctx.number.getText());
        if (legNumber <= 0) {
            addError(ctx, "Erro semântico: o número do leg deve ser > 0, mas foi: " + legNumber);
            return null; // Graceful degradation
        }
        builder.startLeg(legNumber);
        visitChildren(ctx);
        try {
            builder.endLeg();
        } catch (IllegalArgumentException e) {
            addError(ctx, "Erro semântico na validação do leg: " + e.getMessage());
        }
        return builder;
    }

    @Override
    public FlightPlanBuilder visitFromDecl(FlightDSLParser.FromDeclContext ctx) {
        validarAeroportoExiste(ctx.airport.getText(), ctx);
        return builder;
    }

    @Override
    public FlightPlanBuilder visitToDecl(FlightDSLParser.ToDeclContext ctx) {
        validarAeroportoExiste(ctx.airport.getText(), ctx);
        return builder;
    }

    @Override
    public FlightPlanBuilder visitDepartureTimeDecl(FlightDSLParser.DepartureTimeDeclContext ctx) {
        LocalTime time = parseTimeSemantic(ctx.time.getText(), ctx);
        if (time != null && globalDepartureDate != null) {
            LocalDateTime dateTime = LocalDateTime.of(globalDepartureDate, time);
            // Obter aeroporto FROM do contexto pai (leg)
            FlightDSLParser.LegContext legCtx = (FlightDSLParser.LegContext) ctx.getParent();
            try {
                IataCode airport = new IataCode(legCtx.fromDecl().airport.getText());
                builder.withLegDeparture(airport, dateTime);
            } catch (Exception e) {
                // Ignore se falhar, o erro já foi apanhado em visitFromDecl
            }
        }
        return builder;
    }

    @Override
    public FlightPlanBuilder visitArrivalTimeDecl(FlightDSLParser.ArrivalTimeDeclContext ctx) {
        LocalTime time = parseTimeSemantic(ctx.time.getText(), ctx);
        if (time != null && globalDepartureDate != null) {
            LocalDateTime dateTime = LocalDateTime.of(globalDepartureDate, time);
            // Obter aeroporto TO do contexto pai (leg)
            FlightDSLParser.LegContext legCtx = (FlightDSLParser.LegContext) ctx.getParent();
            try {
                IataCode airport = new IataCode(legCtx.toDecl().airport.getText());
                builder.withLegArrival(airport, dateTime);
            } catch (Exception e) {
                // Ignore
            }
        }
        return builder;
    }

    @Override
    public FlightPlanBuilder visitFuelDecl(FlightDSLParser.FuelDeclContext ctx) {
        double amount = Double.parseDouble(ctx.amount.getText());
        try {
            builder.withLegFuel(new FuelLoad(amount));
        } catch (IllegalArgumentException e) {
            addError(ctx, "Erro semântico no combustível: " + e.getMessage());
        }
        
        // Innovation: Extract unit if present
        if (ctx.KG() != null) {
            System.out.println("Fuel unit found: " + ctx.KG().getText());
        }
        return builder;
    }

    @Override
    public FlightPlanBuilder visitFlightProfile(FlightDSLParser.FlightProfileContext ctx) {
        /*
         * EXTENSÃO SINTÁTICA — FLIGHT_PROFILE (não persistida nesta fase)
         *
         * O bloco FLIGHT_PROFILE é uma extensão da DSL validada léxica e sintaticamente
         * pela gramática FlightDSL.g4. A sua presença num ficheiro .flight é completamente
         * válida e não produz erros de parsing.
         *
         * No entanto, o mapeamento dos dados de FLIGHT_PROFILE para o modelo de domínio
         * (FlightPlan / FlightLeg) está fora do âmbito desta fase do Sprint 3.
         * O comportamento actual (aceitar sem persistir) é intencional.
         * Ver docs/US083_FlightDSL_Specification.md, secção "Extensões implementadas".
         */
        LOGGER.info("[FLIGHT_PROFILE] Bloco encontrado e validado pelo parser. Persistência fora de âmbito nesta fase.");
        visitChildren(ctx);
        return builder;
    }

    @Override
    public FlightPlanBuilder visitClimbPhase(FlightDSLParser.ClimbPhaseContext ctx) {
        /*
         * EXTENSÃO SINTÁTICA — Fase de subida (CLIMB).
         * Validada pelo parser (ALTITUDE e SPEED obrigatórios). Não persistida no domínio.
         */
        LOGGER.fine(String.format("[FLIGHT_PROFILE/CLIMB] ALTITUDE=%s SPEED=%s (não persistido)",
                ctx.alt.getText(), ctx.spd.getText()));
        return builder;
    }

    @Override
    public FlightPlanBuilder visitCruisePhase(FlightDSLParser.CruisePhaseContext ctx) {
        /*
         * EXTENSÃO SINTÁTICA — Fase de cruzeiro (CRUISE).
         * Validada pelo parser (SPEED obrigatório). Não persistida no domínio.
         */
        LOGGER.fine(String.format("[FLIGHT_PROFILE/CRUISE] SPEED=%s (não persistido)",
                ctx.spd.getText()));
        return builder;
    }

    @Override
    public FlightPlanBuilder visitDescendPhase(FlightDSLParser.DescendPhaseContext ctx) {
        /*
         * EXTENSÃO SINTÁTICA — Fase de descida (DESCEND).
         * Validada pelo parser (ALTITUDE, SPEED e RATE obrigatórios). Não persistida no domínio.
         */
        String rateSign = ctx.sign != null ? ctx.sign.getText() : "";
        LOGGER.fine(String.format("[FLIGHT_PROFILE/DESCEND] ALTITUDE=%s SPEED=%s RATE=%s%s (não persistido)",
                ctx.alt.getText(), ctx.spd.getText(), rateSign, ctx.rate.getText()));
        return builder;
    }

    @Override
    public FlightPlanBuilder visitSegment(FlightDSLParser.SegmentContext ctx) {
        builder.startSegment();
        visitChildren(ctx);
        try {
            builder.endSegment();
        } catch (IllegalArgumentException e) {
            addError(ctx, "Erro semântico na validação do segmento: " + e.getMessage());
        }
        return builder;
    }

    @Override
    public FlightPlanBuilder visitStartCoord(FlightDSLParser.StartCoordContext ctx) {
        // Implementação de atributos sintetizados durante a descida recursiva
        Coordinates coords = parseCoordinatesSemantic(ctx.lat.getText(), ctx.lon.getText(), ctx);
        if (coords != null) {
            builder.withSegmentStart(coords);
        }
        return builder;
    }

    @Override
    public FlightPlanBuilder visitEndCoord(FlightDSLParser.EndCoordContext ctx) {
        Coordinates coords = parseCoordinatesSemantic(ctx.lat.getText(), ctx.lon.getText(), ctx);
        if (coords != null) {
            builder.withSegmentEnd(coords);
        }
        return builder;
    }

    @Override
    public FlightPlanBuilder visitAltitudeSlot(FlightDSLParser.AltitudeSlotContext ctx) {
        int level = Integer.parseInt(ctx.level.getText());
        int width = Integer.parseInt(ctx.width.getText());
        try {
            builder.addAltitudeSlot(new AltitudeSlot(level, width));
        } catch (IllegalArgumentException e) {
            addError(ctx, "Erro semântico na altitude/largura: " + e.getMessage());
        }
        return builder;
    }

    @Override
    public FlightPlanBuilder visitWindDecl(FlightDSLParser.WindDeclContext ctx) {
        int direction = Integer.parseInt(ctx.direction.getText());
        double speed = Double.parseDouble(ctx.speed.getText());
        try {
            builder.withSegmentWind(new WindCondition(direction, speed));
        } catch (IllegalArgumentException e) {
            addError(ctx, "Erro semântico no vento: " + e.getMessage());
        }
        return builder;
    }

    // ========================================================================
    // Métodos auxiliares — Validação Semântica
    // ========================================================================

    /**
     * Análise Semântica DEPENDENTE do Contexto (LPROG):
     * Verifica se o IataCode existe na BD. Esta validação não pode ser
     * expressa pela gramática (que apenas garante que o token é um ID).
     */
    private IataCode validarAeroportoExiste(final String iataText, ParserRuleContext ctx) {
        IataCode iataCode;
        try {
            iataCode = new IataCode(iataText);
        } catch (IllegalArgumentException e) {
            addError(ctx, "Erro semântico: '" + iataText + "' não é um código IATA válido — " + e.getMessage());
            return null;
        }
        if (airportRepository.ofIdentity(iataCode).isEmpty()) {
            addError(ctx, "Erro semântico (análise dependente do contexto): aeroporto '" + iataText + "' não existe na base de dados.");
            return null;
        }
        return iataCode;
    }

    private Coordinates parseCoordinatesSemantic(final String latText, final String lonText, ParserRuleContext ctx) {
        double lat = Double.parseDouble(latText);
        double lon = Double.parseDouble(lonText);
        try {
            return new Coordinates(lat, lon);
        } catch (IllegalArgumentException e) {
            addError(ctx, "Erro semântico nas coordenadas (" + latText + ", " + lonText + "): " + e.getMessage());
            return null;
        }
    }

    private LocalDate parseDateSemantic(final String dateText, ParserRuleContext ctx) {
        try {
            return LocalDate.parse(dateText);
        } catch (DateTimeParseException e) {
            addError(ctx, "Erro semântico: data inválida '" + dateText + "' — formato esperado: YYYY-MM-DD.");
            return null;
        }
    }

    private LocalTime parseTimeSemantic(final String timeText, ParserRuleContext ctx) {
        try {
            return LocalTime.parse(timeText);
        } catch (DateTimeParseException e) {
            addError(ctx, "Erro semântico: hora inválida '" + timeText + "' — formato esperado: HH:MM.");
            return null;
        }
    }
}
