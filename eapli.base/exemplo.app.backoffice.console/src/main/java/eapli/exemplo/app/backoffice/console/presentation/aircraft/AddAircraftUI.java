package eapli.exemplo.app.backoffice.console.presentation.aircraft;

import eapli.exemplo.aircraftmanagement.application.AddAircraftController;
import eapli.exemplo.aircraftmanagement.domain.AircraftModel;
import eapli.exemplo.aircraftmanagement.domain.OperationalStatus;
import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class AddAircraftUI extends AbstractUI {

    private final AddAircraftController controller = new AddAircraftController();

    @Override
    protected boolean doShow() {
        System.out.println("=== Register New Aircraft in Fleet ===\n");

        try {
            Iterable<AircraftModel> models = controller.getAircraftModels();
            if (!models.iterator().hasNext()) {
                System.out.println("No Aircraft Models available. Please register an Aircraft Model first.");
                return false;
            }

            SelectWidget<AircraftModel> modelSelector = new SelectWidget<>("Select Aircraft Model:", models);
            modelSelector.show();
            AircraftModel selectedModel = modelSelector.selectedElement();
            if (selectedModel == null) {
                return false;
            }

            Set<String> engines = controller.getCertifiedEnginesForModel(selectedModel);
            if (engines.isEmpty()) {
                System.out.println("No certified engines for this model. Please certify an engine for this model first (US057).");
                return false;
            }

            List<String> engineList = new ArrayList<>(engines);
            Collections.sort(engineList);

            System.out.println("\n--- Certified engine models for this aircraft model ---");
            int n = 1;
            for (String eng : engineList) {
                System.out.println("  " + n++ + " - " + eng);
            }
            System.out.println("(Choose the engine that will be fitted on this aircraft.)\n");

            SelectWidget<String> engineSelector = new SelectWidget<>("Select engine (from certified list above):", engineList);
            engineSelector.show();
            String engine = engineSelector.selectedElement();
            if (engine == null) {
                return false;
            }

            Iterable<AirTransportCompany> companies = controller.airTransportCompaniesForFleetRegistration();
            if (!companies.iterator().hasNext()) {
                System.out.println("No Air Transport Companies available. Please register a Company first.");
                return false;
            }
            SelectWidget<AirTransportCompany> companySelector =
                    new SelectWidget<>("Select Air Transport Company:", companies);
            companySelector.show();
            AirTransportCompany selectedCompany = companySelector.selectedElement();
            if (selectedCompany == null) {
                return false;
            }

            String registration = Console.readLine("\nAircraft registration number (unique, e.g. CS-TQM): ");
            if (registration == null || registration.trim().isEmpty()) {
                System.out.println("[ERROR] Registration number is required.");
                return false;
            }

            if (selectedModel.carriesPassengers() && selectedModel.maxPassengerCapacity().value() <= 0) {
                System.out.println("[ERROR] This aircraft model has no passenger capacity defined. "
                        + "Update the model (US055) before adding aircraft to the fleet.");
                return false;
            }

            final int maxPax = selectedModel.maxPassengerCapacity().value();
            System.out.println("\n--- Seats configuration ---");
            if (selectedModel.carriesPassengers()) {
                System.out.println("Model maximum passenger capacity: " + maxPax
                        + " (total seats across all classes must not exceed this — US070 AC2).");
            } else {
                System.out.println("Cargo model: passenger seats must be zero.");
            }

            int firstClass;
            int businessClass;
            int economyClass;
            while (true) {
                firstClass = Console.readInteger("First class seats: ");
                businessClass = Console.readInteger("Business class seats: ");
                economyClass = Console.readInteger("Economy class seats: ");
                final int total = firstClass + businessClass + economyClass;
                if (firstClass < 0 || businessClass < 0 || economyClass < 0) {
                    System.out.println("Seat counts cannot be negative. Please try again.\n");
                    continue;
                }
                if (selectedModel.carriesPassengers() && total > maxPax) {
                    System.out.println("Total seats (" + total + ") exceed the model capacity (" + maxPax + "). Please try again.\n");
                    continue;
                }
                if (!selectedModel.carriesPassengers() && total > 0) {
                    System.out.println("Cargo aircraft cannot have passenger seats. Please try again.\n");
                    continue;
                }
                break;
            }

            String country = Console.readLine("\nRegistration country (ISO 3166-1 alpha-2, e.g. PT; may differ from company home country): ");
            if (country == null || country.trim().isEmpty()) {
                System.out.println("[ERROR] Country code is required.");
                return false;
            }

            List<OperationalStatus> statusChoices = List.of(
                    OperationalStatus.ACTIVE,
                    OperationalStatus.IN_MAINTENANCE,
                    OperationalStatus.RETIRED);
            SelectWidget<OperationalStatus> statusSelector =
                    new SelectWidget<>("Operational status:", statusChoices);
            statusSelector.show();
            OperationalStatus status = statusSelector.selectedElement();
            if (status == null) {
                return false;
            }

            controller.addAircraft(registration.trim(), selectedModel, selectedCompany, engine,
                    firstClass, businessClass, economyClass, country.trim(), status);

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
