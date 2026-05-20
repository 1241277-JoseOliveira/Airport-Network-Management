package eapli.exemplo.app.backoffice.console.presentation.company;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.companymanagement.application.ListCompanyFleetController;
import eapli.exemplo.companymanagement.domain.IataCode;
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

            IataCode iataCode = new IataCode(iata);
            Map.Entry<String, List<Aircraft>> result = listCompanyFleetController.ListCompanyFleet(iataCode);

            System.out.println(result.getKey());
            System.out.println("== Company Aircraft Fleet ==");
            for(int i = 0; i < result.getValue().size(); i++)
            {
                System.out.println((i+1) + ". - " + result.getValue().get(i).toString());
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
