package eapli.exemplo.flightplanmanagement.application;

import eapli.exemplo.flightplanmanagement.domain.FlightLeg;
import eapli.exemplo.flightplanmanagement.domain.FlightPlan;
import eapli.exemplo.flightplanmanagement.domain.FlightProfile;
import eapli.exemplo.flightplanmanagement.domain.FlightSegment;

import java.util.List;
import java.util.Locale;

/**
 * Serviço de aplicação que exporta um {@link FlightPlan} para o formato CSV
 * consumido pelo simulador C.
 *
 * <p>Formato do CSV (baseado em {@code scomp/test_extended_final.csv}):
 * <pre>
 * FlightID,Type,LatInit,LonInit,AltInit,Speed,LatTarget,LonTarget,AltTarget,
 *   Fuel,WingArea,AspectRatio,OswaldE,EmptyWeight,Payload,NumEngines,TSFC,ThrustV0,ThrustVMax
 * </pre>
 *
 * <p>Para cada {@link FlightLeg}, são geradas 3 linhas: Climb, Cruise, Descend.
 * Os dados de física da aeronave são obtidos do {@code AircraftModel} quando disponíveis;
 * caso contrário, são usados valores default do ficheiro de referência do simulador.
 *
 * @see FlightPlan
 * @see FlightProfile
 */
public class FlightPlanCsvExporter {

    // ========================================================================
    // Defaults de física da aeronave — usados quando AircraftModel não expõe os campos.
    // TODO: mapear do AircraftModel quando os campos forem adicionados ao modelo de domínio.
    // Valores de referência: scomp/test_extended_final.csv (voo 1234, Boeing 747-type)
    // ========================================================================
    private static final double DEFAULT_WING_AREA      = 845.0;
    private static final double DEFAULT_ASPECT_RATIO   = 7.53;
    private static final double DEFAULT_OSWALD_E       = 0.84;
    private static final double DEFAULT_EMPTY_WEIGHT   = 276800.0;
    private static final double DEFAULT_PAYLOAD        = 42800.0;
    private static final int    DEFAULT_NUM_ENGINES    = 4;
    private static final double DEFAULT_TSFC           = 1.6e-4;
    private static final double DEFAULT_THRUST_V0      = 338000.0;
    private static final double DEFAULT_THRUST_VMAX    = 180000.0;

    // Altitude de cruzeiro por omissão (metros), usada quando o perfil não define
    private static final double DEFAULT_CRUISE_ALT_M  = 3000.0;

    // Cabeçalho do CSV — deve corresponder exactamente ao formato do simulador C
    private static final String CSV_HEADER =
            "FlightID,Type,LatInit,LonInit,AltInit,Speed,LatTarget,LonTarget,AltTarget," +
            "Fuel,WingArea,AspectRatio,OswaldE,EmptyWeight,Payload,NumEngines,TSFC,ThrustV0,ThrustVMax,WindDirectionDeg,WindSpeedKnots\n";

    /**
     * Exporta o plano de voo completo para uma String CSV pronta a escrever em ficheiro.
     *
     * @param flightPlan o plano de voo a exportar
     * @return conteúdo CSV com cabeçalho + uma linha por fase por leg
     */
    public String export(final FlightPlan flightPlan) {
        if (flightPlan == null) {
            throw new IllegalArgumentException("O FlightPlan não pode ser nulo.");
        }

        // Extrair a parte numérica do designador (ex: "TP1234" → 1234)
        int flightId = extractFlightId(flightPlan.flightDesignator().value());

        StringBuilder csv = new StringBuilder(CSV_HEADER);

        for (FlightLeg leg : flightPlan.legs()) {
            csv.append(exportLeg(leg, flightId));
        }

        return csv.toString();
    }

    /**
     * Exporta um lote (batch) de planos de voo para uma String CSV pronta a escrever em ficheiro.
     *
     * @param flightPlans a lista de planos de voo a exportar
     * @return conteúdo CSV com cabeçalho + as linhas de todas as legs de todos os planos
     */
    public String exportBatch(final List<FlightPlan> flightPlans) {
        if (flightPlans == null || flightPlans.isEmpty()) {
            throw new IllegalArgumentException("A lista de FlightPlans não pode estar vazia.");
        }

        StringBuilder csv = new StringBuilder(CSV_HEADER);

        for (FlightPlan flightPlan : flightPlans) {
            int flightId = extractFlightId(flightPlan.flightDesignator().value());
            for (FlightLeg leg : flightPlan.legs()) {
                csv.append(exportLeg(leg, flightId));
            }
        }

        return csv.toString();
    }

    // ========================================================================
    // Lógica de exportação por leg
    // ========================================================================

    private String exportLeg(final FlightLeg leg, final int flightId) {
        List<FlightSegment> segments = leg.segments();
        double fuel = leg.fuelLoad().amountKg();
        FlightProfile profile = leg.flightProfile();

        // Parâmetros de física (TODO: mapear do AircraftModel quando disponível)
        double wingArea    = DEFAULT_WING_AREA;
        double aspectRatio = DEFAULT_ASPECT_RATIO;
        double oswaldE     = DEFAULT_OSWALD_E;
        double emptyWeight = DEFAULT_EMPTY_WEIGHT;
        double payload     = DEFAULT_PAYLOAD;
        int    numEngines  = DEFAULT_NUM_ENGINES;
        double tsfc        = DEFAULT_TSFC;
        double thrustV0    = DEFAULT_THRUST_V0;
        double thrustVMax  = DEFAULT_THRUST_VMAX;

        StringBuilder sb = new StringBuilder();

        if (profile != null) {
            // ----------------------------------------------------------------
            // COM FlightProfile: usar os dados das fases para Type e Speed
            // ----------------------------------------------------------------
            FlightSegment climbSeg   = segments.get(0);
            FlightSegment descendSeg = segments.get(segments.size() - 1);
            // O segmento de cruzeiro é o do meio (ou o mesmo se só houver 1 segmento)
            FlightSegment cruiseSeg  = segments.size() > 2
                    ? segments.get(segments.size() / 2)
                    : (segments.size() > 1 ? segments.get(1) : segments.get(0));

            double climbAlt   = profile.climbProfile().altitudeMetresValue();
            double cruiseAlt  = (profile.cruiseProfile().altitude() != null)
                    ? profile.cruiseProfile().altitudeMetresValue()
                    : (climbAlt > 0 ? climbAlt : DEFAULT_CRUISE_ALT_M);

            // Linha CLIMB
            int climbWindDir = climbSeg.windCondition() != null ? climbSeg.windCondition().directionDegrees() : 0;
            double climbWindSpeed = climbSeg.windCondition() != null ? climbSeg.windCondition().speedKnots() : 0.0;
            sb.append(formatLine(
                    flightId, "Climb",
                    climbSeg.startCoordinates().latitude(),  climbSeg.startCoordinates().longitude(),
                    0.0, profile.climbProfile().speedKnotsValue(),
                    climbSeg.endCoordinates().latitude(),    climbSeg.endCoordinates().longitude(),
                    climbAlt,
                    fuel, wingArea, aspectRatio, oswaldE, emptyWeight, payload, numEngines, tsfc, thrustV0, thrustVMax, climbWindDir, climbWindSpeed));

            // Linha CRUISE
            int cruiseWindDir = cruiseSeg.windCondition() != null ? cruiseSeg.windCondition().directionDegrees() : 0;
            double cruiseWindSpeed = cruiseSeg.windCondition() != null ? cruiseSeg.windCondition().speedKnots() : 0.0;
            sb.append(formatLine(
                    flightId, "Cruise",
                    cruiseSeg.startCoordinates().latitude(),  cruiseSeg.startCoordinates().longitude(),
                    cruiseAlt, profile.cruiseProfile().speedKnotsValue(),
                    cruiseSeg.endCoordinates().latitude(),    cruiseSeg.endCoordinates().longitude(),
                    cruiseAlt,
                    fuel, wingArea, aspectRatio, oswaldE, emptyWeight, payload, numEngines, tsfc, thrustV0, thrustVMax, cruiseWindDir, cruiseWindSpeed));

            // Linha DESCEND
            int descendWindDir = descendSeg.windCondition() != null ? descendSeg.windCondition().directionDegrees() : 0;
            double descendWindSpeed = descendSeg.windCondition() != null ? descendSeg.windCondition().speedKnots() : 0.0;
            sb.append(formatLine(
                    flightId, "Descend",
                    descendSeg.startCoordinates().latitude(), descendSeg.startCoordinates().longitude(),
                    cruiseAlt, profile.descendProfile().speedKnotsValue(),
                    descendSeg.endCoordinates().latitude(),   descendSeg.endCoordinates().longitude(),
                    0.0,
                    fuel, wingArea, aspectRatio, oswaldE, emptyWeight, payload, numEngines, tsfc, thrustV0, thrustVMax, descendWindDir, descendWindSpeed));

        } else {
            // ----------------------------------------------------------------
            // SEM FlightProfile: inferir as fases a partir dos segmentos
            // O 1.º segmento → Climb, o último → Descend, os do meio → Cruise
            // ----------------------------------------------------------------
            FlightSegment climbSeg   = segments.get(0);
            FlightSegment descendSeg = segments.get(segments.size() - 1);

            // Speed inferida da condição de vento (único valor disponível no segmento)
            // Usamos a velocidade do vento como proxy — ou 0 se não disponível
            double climbSpeed   = getSpeedFromSegment(climbSeg);
            double descendSpeed = getSpeedFromSegment(descendSeg);
            double cruiseAlt    = DEFAULT_CRUISE_ALT_M;

            // Linha CLIMB
            int climbWindDir = climbSeg.windCondition() != null ? climbSeg.windCondition().directionDegrees() : 0;
            double climbWindSpeed = climbSeg.windCondition() != null ? climbSeg.windCondition().speedKnots() : 0.0;
            sb.append(formatLine(
                    flightId, "Climb",
                    climbSeg.startCoordinates().latitude(),  climbSeg.startCoordinates().longitude(),
                    0.0, climbSpeed,
                    climbSeg.endCoordinates().latitude(),    climbSeg.endCoordinates().longitude(),
                    cruiseAlt,
                    fuel, wingArea, aspectRatio, oswaldE, emptyWeight, payload, numEngines, tsfc, thrustV0, thrustVMax, climbWindDir, climbWindSpeed));

            // Linhas CRUISE — para cada segmento do meio
            if (segments.size() > 2) {
                for (int i = 1; i < segments.size() - 1; i++) {
                    FlightSegment cruiseSeg = segments.get(i);
                    double cruiseSpeed = getSpeedFromSegment(cruiseSeg);
                    int cruiseWindDir = cruiseSeg.windCondition() != null ? cruiseSeg.windCondition().directionDegrees() : 0;
                    double cruiseWindSpeed = cruiseSeg.windCondition() != null ? cruiseSeg.windCondition().speedKnots() : 0.0;
                    sb.append(formatLine(
                            flightId, "Cruise",
                            cruiseSeg.startCoordinates().latitude(), cruiseSeg.startCoordinates().longitude(),
                            cruiseAlt, cruiseSpeed,
                            cruiseSeg.endCoordinates().latitude(),   cruiseSeg.endCoordinates().longitude(),
                            cruiseAlt,
                            fuel, wingArea, aspectRatio, oswaldE, emptyWeight, payload, numEngines, tsfc, thrustV0, thrustVMax, cruiseWindDir, cruiseWindSpeed));
                }
            } else {
                // Apenas 1 ou 2 segmentos — usar o primeiro como Cruise também
                double cruiseSpeed = getSpeedFromSegment(climbSeg);
                int cruiseWindDir = climbSeg.windCondition() != null ? climbSeg.windCondition().directionDegrees() : 0;
                double cruiseWindSpeed = climbSeg.windCondition() != null ? climbSeg.windCondition().speedKnots() : 0.0;
                sb.append(formatLine(
                        flightId, "Cruise",
                        climbSeg.startCoordinates().latitude(), climbSeg.startCoordinates().longitude(),
                        cruiseAlt, cruiseSpeed,
                        climbSeg.endCoordinates().latitude(),   climbSeg.endCoordinates().longitude(),
                        cruiseAlt,
                        fuel, wingArea, aspectRatio, oswaldE, emptyWeight, payload, numEngines, tsfc, thrustV0, thrustVMax, cruiseWindDir, cruiseWindSpeed));
            }

            // Linha DESCEND
            int descendWindDir = descendSeg.windCondition() != null ? descendSeg.windCondition().directionDegrees() : 0;
            double descendWindSpeed = descendSeg.windCondition() != null ? descendSeg.windCondition().speedKnots() : 0.0;
            sb.append(formatLine(
                    flightId, "Descend",
                    descendSeg.startCoordinates().latitude(), descendSeg.startCoordinates().longitude(),
                    cruiseAlt, descendSpeed,
                    descendSeg.endCoordinates().latitude(),   descendSeg.endCoordinates().longitude(),
                    0.0,
                    fuel, wingArea, aspectRatio, oswaldE, emptyWeight, payload, numEngines, tsfc, thrustV0, thrustVMax, descendWindDir, descendWindSpeed));
        }

        return sb.toString();
    }

    // ========================================================================
    // Utilitários
    // ========================================================================

    /**
     * Formata uma linha CSV de acordo com o formato exacto do simulador C.
     * {@code %.1e} para TSFC garante notação científica com 1 decimal (ex: 1.6e-04).
     */
    private String formatLine(int flightId, String type,
                              double latInit, double lonInit, double altInit, double speed,
                              double latTarget, double lonTarget, double altTarget,
                              double fuel, double wingArea, double aspectRatio, double oswaldE,
                              double emptyWeight, double payload, int numEngines,
                              double tsfc, double thrustV0, double thrustVMax,
                              int windDir, double windSpeed) {
        return String.format(Locale.US, "%d,%s,%.4f,%.4f,%.1f,%.1f,%.4f,%.4f,%.1f,%.1f,%.1f,%.2f,%.2f,%.1f,%.1f,%d,%.1e,%.1f,%.1f,%d,%.1f\n",
                flightId, type,
                latInit, lonInit, altInit, speed,
                latTarget, lonTarget, altTarget,
                fuel, wingArea, aspectRatio, oswaldE,
                emptyWeight, payload, numEngines,
                tsfc, thrustV0, thrustVMax,
                windDir, windSpeed);
    }

    /**
     * Extrai a parte numérica de um designador de voo (ex: "TP1234" → 1234).
     * Usa a primeira sequência de dígitos encontrada.
     *
     * @param designatorValue o valor do designador (ex: "TP1234")
     * @return inteiro correspondente à parte numérica
     */
    private int extractFlightId(final String designatorValue) {
        String digits = designatorValue.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(digits);
    }

    /**
     * Obtém uma velocidade proxy a partir de um segmento (via vento).
     * Quando não há FlightProfile, o único valor numérico disponível no
     * FlightSegment é a velocidade do vento — usado como fallback.
     *
     * @param segment o segmento de rota
     * @return velocidade do vento em knots, ou 0.0 se não disponível
     */
    private double getSpeedFromSegment(final FlightSegment segment) {
        if (segment.windCondition() != null) {
            return segment.windCondition().speedKnots();
        }
        return 0.0;
    }
}
