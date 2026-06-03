package eapli.exemplo.app.backoffice.console.presentation.flightplan;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.airportmanagement.domain.Coordinates;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.flightplanmanagement.application.CreateFlightRouteController;
import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.exemplo.flightplanmanagement.domain.RouteDesignator;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.ArrayList;
import java.util.List;

public class CreateFlightRouteUI extends AbstractUI {

    private final CreateFlightRouteController controller = new CreateFlightRouteController();
    private final AirportRepository airportRepository = PersistenceContext.repositories().airports();

    @Override
    protected boolean doShow() {
        try {
            String name = Console.readLine("Route name (Must be 2 letters followed by up to 4 digits (ex: TP12)): ");
            RouteDesignator designator = new RouteDesignator(name);

            Airport startAirport = null;
            Airport endAirport = null;
            Iterable<Airport> airports = airportRepository.findAll();

            do {
                String iata = Console.readLine("Start airport IATA Code (3 letters): ");
                IataCode iataCode = new IataCode(iata);

                for(Airport airport : airports)
                    if(airport.identity().equals(iataCode))
                        startAirport = airport;

                if(startAirport == null)
                    System.out.println("Airport with given IATA Code does not exist!");
            }while(startAirport == null);

            do {
                String iata = Console.readLine("End airport IATA Code (3 letters): ");
                IataCode iataCode = new IataCode(iata);

                for(Airport airport : airports)
                    if(airport.identity().equals(iataCode))
                        endAirport = airport;

                if(endAirport == null)
                    System.out.println("Airport with given IATA Code does not exist!");
            }while(endAirport == null);

            final FlightRoute route = controller.registerFlightRoute(designator, startAirport, endAirport);

            System.out.println("\n Flight Route successfully created!");
            System.out.println("   Designation: " + route.getDesignator());
            System.out.println("   Start Airport IATA: " + route.getStartAirport().identity());
            System.out.println("   End Airport IATA: " + route.getEndAirport().identity());

        } catch (final IllegalArgumentException e) {
            System.out.println("\n ERRO: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Create Flight Route";
    }
}
