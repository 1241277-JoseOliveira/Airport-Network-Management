package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.application.AddAircraftController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import java.util.Set;

public class AddAircraftUI extends AbstractUI {

    private final AddAircraftController controller = new AddAircraftController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Register New Aircraft in Fleet ===\n");

        try {
            Iterable<eapli.exemplo.aircraftmanagement.domain.AircraftModel> models = controller.getAircraftModels();
            if (!models.iterator().hasNext()) {
                System.out.println("No Aircraft Models available. Please register an Aircraft Model first.");
                return false;
            }
            eapli.framework.presentation.console.SelectWidget<eapli.exemplo.aircraftmanagement.domain.AircraftModel> modelSelector = new eapli.framework.presentation.console.SelectWidget<>("Select Aircraft Model:", models);
            modelSelector.show();
            eapli.exemplo.aircraftmanagement.domain.AircraftModel selectedModel = modelSelector.selectedElement();
            if (selectedModel == null) return false;

            Set<String> engines = controller.getCertifiedEnginesForModel(selectedModel);
            if (engines.isEmpty()) {
                System.out.println("No certified engines for this model. Please certify an engine first (US057).");
                return false;
            }

            String registration = Console.readLine("\nAircraft Registration (e.g., CS-TQM): ");

            Iterable<eapli.exemplo.companymanagement.domain.AirTransportCompany> companies = controller.getAirTransportCompanies();
            if (!companies.iterator().hasNext()) {
                System.out.println("No Air Transport Companies available. Please register a Company first.");
                return false;
            }
            eapli.framework.presentation.console.SelectWidget<eapli.exemplo.companymanagement.domain.AirTransportCompany> companySelector = new eapli.framework.presentation.console.SelectWidget<>("Select Air Transport Company:", companies);
            companySelector.show();
            eapli.exemplo.companymanagement.domain.AirTransportCompany selectedCompany = companySelector.selectedElement();
            if (selectedCompany == null) return false;

            // Engine selection via numbered list
            java.util.List<String> engineList = new java.util.ArrayList<>(engines);
            eapli.framework.presentation.console.SelectWidget<String> engineSelector = new eapli.framework.presentation.console.SelectWidget<>("Select Engine:", engineList);
            engineSelector.show();
            String engine = engineSelector.selectedElement();
            if (engine == null) return false;

            System.out.println("\n--- Seats Configuration ---");
            int firstClass = Console.readInteger("First Class Seats: ");
            int businessClass = Console.readInteger("Business Class Seats: ");
            int economyClass = Console.readInteger("Economy Class Seats: ");
            String country = Console.readLine("\nRegistration Country Code (e.g., PT): ");

            controller.addAircraft(registration, selectedModel, selectedCompany, engine,
                    firstClass, businessClass, economyClass, country);

            System.out.println("\n>>> Aircraft registered successfully! <<<");

        } catch (Exception e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Add Aircraft";
    }
}