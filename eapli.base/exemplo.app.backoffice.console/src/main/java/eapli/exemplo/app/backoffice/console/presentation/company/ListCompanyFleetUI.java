package eapli.exemplo.app.backoffice.console.presentation.company;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.companymanagement.application.ListCompanyFleetController;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class ListCompanyFleetUI extends AbstractUI {
    private final ListCompanyFleetController listCompanyFleetController = new ListCompanyFleetController();

    @Override
    protected boolean doShow() {
        System.out.println("=== List Air Company's Aircraft Fleet ===\n");

        try {
            String iata = Console.readLine("Enter company's IATA Code: ");

            System.out.println("Select list filter:");
            System.out.println("1. Specific Model");
            System.out.println("2. Specific Company");
            System.out.println("3. Specific Capacity");
            System.out.println("Other. Default (full fleet)");
            int option = Console.readInteger("Filter number: ");

            Object obj = null;
            switch (option)
            {
                case 1:
                    AircraftModelRepository modelRepository = PersistenceContext.repositories().aircraftModels();
                    long id = Console.readLong("Insert Model ID: ");
                    obj = modelRepository.ofIdentity(id)
                            .orElseThrow(() -> new IllegalArgumentException("Model of ID " + id + " does not exist!"));
                    break;
                case 2:
                    obj = Console.readLine("Insert manufacturer name: ");
                    break;
                case 3:
                    obj = Console.readInteger("Insert capacity: ");
                    break;
            }
            IataCode iataCode = new IataCode(iata);
            Map.Entry<String, List<Aircraft>> result = listCompanyFleetController.ListCompanyFleet(iataCode, option, obj);

            System.out.println(result.getKey());
            if(!result.getValue().isEmpty())
            {
                System.out.println("== Company Aircraft Fleet ==");
                for(int i = 0; i < result.getValue().size(); i++)
                {
                    System.out.println((i+1) + ". - " + result.getValue().get(i).toString());
                }
            }

        } catch (Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "List Air Company's Aircraft Fleet";
    }
}
