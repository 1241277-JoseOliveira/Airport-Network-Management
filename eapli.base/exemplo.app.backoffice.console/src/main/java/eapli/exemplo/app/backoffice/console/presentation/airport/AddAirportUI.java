package eapli.exemplo.app.backoffice.console.presentation.airport;

import eapli.exemplo.airportmanagement.application.AddAirportController;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.SelectWidget;
import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.app.backoffice.console.presentation.aircontrolarea.AirControlAreaPrinter;

public class AddAirportUI extends AbstractUI {

    private final AddAirportController controller = new AddAirportController();

    @Override
    protected boolean doShow() {
        final Iterable<AirControlArea> areas = this.controller.airControlAreas();
        
        final SelectWidget<AirControlArea> selector = new SelectWidget<>("Selecione a Área de Controlo Aéreo:", areas, new AirControlAreaPrinter());
        selector.show();
        final AirControlArea selectedArea = selector.selectedElement();
        
        if (selectedArea == null) {
            System.out.println("É obrigatório selecionar uma Área de Controlo Aéreo. Registo cancelado.");
            return false;
        }

        final String iata = Console.readLine("Código IATA (3 letras): ");
        final String icao = Console.readLine("Código ICAO (4 letras): ");
        final String name = Console.readLine("Nome do Aeroporto: ");
        final String town = Console.readLine("Cidade: ");
        final String country = Console.readLine("País (Código ISO 2 letras): ");
        final double lat = Console.readDouble("Latitude: ");
        final double lon = Console.readDouble("Longitude: ");
        final double elevation = Console.readDouble("Elevação (metros acima do nível do mar): ");

        try {
            this.controller.addAirport(iata, icao, name, town, country, lat, lon, elevation, selectedArea);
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