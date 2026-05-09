package eapli.exemplo.flightplanmanagement.application.antlr;

import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLBaseVisitor;
import eapli.exemplo.flightplanmanagement.antlr.FlightDSLParser;
import eapli.exemplo.flightplanmanagement.domain.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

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

    private final FlightPlanBuilder builder = new FlightPlanBuilder();
    private final AirportRepository airportRepository;
    private LocalDate globalDepartureDate;

    public FlightDSLImporterVisitor(final AirportRepository airportRepository) {
        this.airportRepository = airportRepository;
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
            throw new IllegalArgumentException(
                    "Erro semântico no designador de voo '" + designatorText + "': " + e.getMessage());
        }
        return builder;
    }

    @Override
    public FlightPlanBuilder visitDepartureDecl(FlightDSLParser.DepartureDeclContext ctx) {
        // Análise Semântica dependente do contexto: verificar aeroporto na BD
        validarAeroportoExiste(ctx.airport.getText());
        // Análise Semântica independente do contexto: parsing data/hora
        this.globalDepartureDate = parseDateSemantic(ctx.date.getText());
        parseTimeSemantic(ctx.time.getText());
        return builder;
    }

    @Override
    public FlightPlanBuilder visitArrivalDecl(FlightDSLParser.ArrivalDeclContext ctx) {
        validarAeroportoExiste(ctx.airport.getText());
        parseDateSemantic(ctx.date.getText());
        parseTimeSemantic(ctx.time.getText());
        return builder;
    }

    @Override
    public FlightPlanBuilder visitLeg(FlightDSLParser.LegContext ctx) {
        // Aqui é feito o lookahead de tokens: o Parser já validou LEG INT ... END_LEG
        int legNumber = Integer.parseInt(ctx.number.getText());
        if (legNumber <= 0) {
            throw new IllegalArgumentException(
                    "Erro semântico: o número do leg deve ser > 0, mas foi: " + legNumber);
        }
        builder.startLeg(legNumber);
        visitChildren(ctx);
        builder.endLeg();
        return builder;
    }

    @Override
    public FlightPlanBuilder visitFromDecl(FlightDSLParser.FromDeclContext ctx) {
        validarAeroportoExiste(ctx.airport.getText());
        return builder;
    }

    @Override
    public FlightPlanBuilder visitToDecl(FlightDSLParser.ToDeclContext ctx) {
        validarAeroportoExiste(ctx.airport.getText());
        return builder;
    }

    @Override
    public FlightPlanBuilder visitDepartureTimeDecl(FlightDSLParser.DepartureTimeDeclContext ctx) {
        LocalTime time = parseTimeSemantic(ctx.time.getText());
        LocalDateTime dateTime = LocalDateTime.of(globalDepartureDate, time);
        // Obter aeroporto FROM do contexto pai (leg)
        FlightDSLParser.LegContext legCtx = (FlightDSLParser.LegContext) ctx.getParent();
        IataCode airport = new IataCode(legCtx.fromDecl().airport.getText());
        builder.withLegDeparture(airport, dateTime);
        return builder;
    }

    @Override
    public FlightPlanBuilder visitArrivalTimeDecl(FlightDSLParser.ArrivalTimeDeclContext ctx) {
        LocalTime time = parseTimeSemantic(ctx.time.getText());
        LocalDateTime dateTime = LocalDateTime.of(globalDepartureDate, time);
        // Obter aeroporto TO do contexto pai (leg)
        FlightDSLParser.LegContext legCtx = (FlightDSLParser.LegContext) ctx.getParent();
        IataCode airport = new IataCode(legCtx.toDecl().airport.getText());
        builder.withLegArrival(airport, dateTime);
        return builder;
    }

    @Override
    public FlightPlanBuilder visitFuelDecl(FlightDSLParser.FuelDeclContext ctx) {
        double amount = Double.parseDouble(ctx.amount.getText());
        try {
            builder.withLegFuel(new FuelLoad(amount));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Erro semântico no combustível: " + e.getMessage());
        }
        return builder;
    }

    @Override
    public FlightPlanBuilder visitSegment(FlightDSLParser.SegmentContext ctx) {
        builder.startSegment();
        visitChildren(ctx);
        builder.endSegment();
        return builder;
    }

    @Override
    public FlightPlanBuilder visitStartCoord(FlightDSLParser.StartCoordContext ctx) {
        // Implementação de atributos sintetizados durante a descida recursiva
        builder.withSegmentStart(parseCoordinatesSemantic(ctx.lat.getText(), ctx.lon.getText()));
        return builder;
    }

    @Override
    public FlightPlanBuilder visitEndCoord(FlightDSLParser.EndCoordContext ctx) {
        builder.withSegmentEnd(parseCoordinatesSemantic(ctx.lat.getText(), ctx.lon.getText()));
        return builder;
    }

    @Override
    public FlightPlanBuilder visitAltitudeSlot(FlightDSLParser.AltitudeSlotContext ctx) {
        int level = Integer.parseInt(ctx.level.getText());
        try {
            builder.addAltitudeSlot(new AltitudeSlot(level));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Erro semântico na altitude: " + e.getMessage());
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
            throw new IllegalArgumentException("Erro semântico no vento: " + e.getMessage());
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
    private IataCode validarAeroportoExiste(final String iataText) {
        IataCode iataCode;
        try {
            iataCode = new IataCode(iataText);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Erro semântico: '" + iataText + "' não é um código IATA válido — " + e.getMessage());
        }
        if (airportRepository.ofIdentity(iataCode).isEmpty()) {
            throw new IllegalArgumentException(
                    "Erro semântico (análise dependente do contexto): aeroporto '"
                            + iataText + "' não existe na base de dados.");
        }
        return iataCode;
    }

    private Coordinates parseCoordinatesSemantic(final String latText, final String lonText) {
        double lat = Double.parseDouble(latText);
        double lon = Double.parseDouble(lonText);
        try {
            return new Coordinates(lat, lon);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Erro semântico nas coordenadas (" + latText + ", " + lonText + "): " + e.getMessage());
        }
    }

    private LocalDate parseDateSemantic(final String dateText) {
        try {
            return LocalDate.parse(dateText);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Erro semântico: data inválida '" + dateText + "' — formato esperado: YYYY-MM-DD.");
        }
    }

    private LocalTime parseTimeSemantic(final String timeText) {
        try {
            return LocalTime.parse(timeText);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Erro semântico: hora inválida '" + timeText + "' — formato esperado: HH:MM.");
        }
    }
}
