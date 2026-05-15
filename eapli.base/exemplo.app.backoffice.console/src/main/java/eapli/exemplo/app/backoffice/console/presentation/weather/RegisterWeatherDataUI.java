package eapli.exemplo.app.backoffice.console.presentation.weather;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.weathermanagement.application.RegisterWeatherDataController;
import eapli.exemplo.weathermanagement.domain.PrecipitationType;
import eapli.exemplo.weathermanagement.domain.WeatherData;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@SuppressWarnings("squid:S106")
public class RegisterWeatherDataUI extends AbstractUI {

    private final RegisterWeatherDataController controller = new RegisterWeatherDataController();

    @Override
    protected boolean doShow() {
        final Iterable<AirControlArea> areas = controller.airControlAreas();
        if (!areas.iterator().hasNext()) {
            System.out.println("Não existem áreas de controlo aéreo registadas. Registe uma área primeiro (US050).");
            return false;
        }

        final SelectWidget<AirControlArea> selector = new SelectWidget<>("Selecione a Air Control Area:", areas);
        selector.show();
        final AirControlArea selectedArea = selector.selectedElement();
        if (selectedArea == null) {
            System.out.println("Seleção cancelada.");
            return false;
        }

        try {
            final LocalDate referenceDate = readDate("Data de referência (AAAA-MM-DD): ");
            final String source = Console.readLine("Fonte dos dados (Enter = MANUAL): ");

            System.out.println("\n--- Condição meteorológica ---");
            final double windSpeed = Console.readDouble("Velocidade do vento (m/s): ");
            final double windDirection = Console.readDouble("Direção do vento (graus, 0-360): ");
            final double visibility = Console.readDouble("Visibilidade (km): ");
            final PrecipitationType precipitationType = readPrecipitationType();
            final double precipitationIntensity = Console.readDouble("Intensidade de precipitação (mm/h): ");
            final double temperature = Console.readDouble("Temperatura (°C): ");

            final WeatherData data = controller.registerWeatherData(
                    selectedArea.areaCode().toString(),
                    referenceDate,
                    source,
                    windSpeed,
                    windDirection,
                    visibility,
                    precipitationType,
                    precipitationIntensity,
                    temperature);

            System.out.println("\n>>> Weather data registered successfully! <<<");
            System.out.println("   Área: " + data.areaCode());
            System.out.println("   Data: " + data.referenceDate());
            System.out.println("   Fonte: " + data.source());
            System.out.println("   Condições: " + data.conditions().size());

        } catch (final Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }

        return true;
    }

    private static LocalDate readDate(final String prompt) {
        while (true) {
            final String text = Console.readLine(prompt);
            try {
                return LocalDate.parse(text.trim());
            } catch (final DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato AAAA-MM-DD.");
            }
        }
    }

    private static PrecipitationType readPrecipitationType() {
        System.out.println("Tipos: NONE, RAIN, SNOW, HAIL");
        while (true) {
            final String text = Console.readLine("Tipo de precipitação: ").trim().toUpperCase();
            try {
                return PrecipitationType.valueOf(text);
            } catch (final IllegalArgumentException e) {
                System.out.println("Tipo inválido.");
            }
        }
    }

    @Override
    public String headline() {
        return "Register Weather Data (US041)";
    }
}
