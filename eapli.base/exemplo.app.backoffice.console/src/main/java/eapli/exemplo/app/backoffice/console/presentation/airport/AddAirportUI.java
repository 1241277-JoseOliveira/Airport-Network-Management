package eapli.exemplo.app.backoffice.console.presentation.airport;

import eapli.exemplo.airportmanagement.application.AddAirportController;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.io.util.Console;

public class AddAirportUI extends AbstractUI {

    private final AddAirportController controller = new AddAirportController();

    @Override
    protected boolean doShow() {
        final String iata = Console.readLine("Código IATA (3 letras): ");
        final String icao = Console.readLine("Código ICAO (4 letras): ");
        final String name = Console.readLine("Nome do Aeroporto: ");
        final String town = Console.readLine("Cidade: ");
        final String country = Console.readLine("País (Código ISO 2 letras): ");
        final double lat = Console.readDouble("Latitude: ");
        final double lon = Console.readDouble("Longitude: ");
        final double elevation = Console.readDouble("Elevação (metros acima do nível do mar): ");
        final String areaCode = Console.readLine("Código da Air Control Area: ");

        try {
            this.controller.addAirport(iata, icao, name, town, country, lat, lon, elevation, areaCode);
            System.out.println("\nAeroporto registado com sucesso!");
        } catch (final IllegalArgumentException e) {
            System.out.println("\nERRO de Validação: " + e.getMessage());
        } catch (final Exception e) {
            System.out.println("\nERRO ao guardar na Base de Dados. Verifique se os códigos IATA/ICAO já existem.");
        }
        return false;
    }

    @Override
    public String headline() {
        return "Registar Novo Aeroporto";
    }
}