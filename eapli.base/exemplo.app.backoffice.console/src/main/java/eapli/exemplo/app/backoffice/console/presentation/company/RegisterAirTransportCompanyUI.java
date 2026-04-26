package eapli.exemplo.app.backoffice.console.presentation.company;

import eapli.exemplo.companymanagement.application.RegisterAirTransportCompanyController;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

/**
 * UI for Registering an Air Transport Company.
 *
 * @author US060
 */
public class RegisterAirTransportCompanyUI extends AbstractUI {

    private final RegisterAirTransportCompanyController controller = new RegisterAirTransportCompanyController();

    @Override
    protected boolean doShow() {
        final String designation = Console.readLine("Designation (Company Name): ");
        final String iata = Console.readLine("IATA Code (2 characters): ");
        final String icao = Console.readLine("ICAO Code (3 characters): ");

        try {
            this.controller.registerCompany(designation, iata, icao);
            System.out.println("\nAir Transport Company " + designation + " registered successfully!\n");
            return true;
        } catch (final IllegalArgumentException e) {
            System.out.println("\n[ERROR] Domain Validation Failed: " + e.getMessage() + "\n");
        } catch (final IntegrityViolationException e) {
            System.out.println("\n[ERROR] A company with the same Identity or ICAO Code already exists.\n");
        } catch (final Exception e) {
            System.out.println("\n[ERROR] An unexpected error occurred: " + e.getMessage() + "\n");
        }

        return false;
    }

    @Override
    public String headline() {
        return "Register Air Transport Company";
    }
}
