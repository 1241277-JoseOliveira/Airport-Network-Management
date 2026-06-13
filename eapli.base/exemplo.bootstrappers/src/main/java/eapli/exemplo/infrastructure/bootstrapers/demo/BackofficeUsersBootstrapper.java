package eapli.exemplo.infrastructure.bootstrapers.demo;

import java.util.HashSet;
import java.util.Set;

import eapli.exemplo.infrastructure.bootstrapers.AbstractUserBootstrapper;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.framework.actions.Action;
import eapli.framework.infrastructure.authz.domain.model.Role;

public class BackofficeUsersBootstrapper extends AbstractUserBootstrapper implements Action {

    @SuppressWarnings("squid:S2068")
    private static final String PASSWORD1 = "Password1";

    @Override
    public boolean execute() {
        registerBackofficeOperator("operator1", PASSWORD1, "Maria",  "Silva",     "maria.silva@alsafe.com");
        registerPilot(            "pilot1",    PASSWORD1, "Carlos", "Ferreira",  "carlos.ferreira@alsafe.com");
        registerPilot(            "pilot2",    PASSWORD1, "Ana",    "Rodrigues", "ana.rodrigues@alsafe.com");
        registerPilot(            "pilot3",    PASSWORD1, "John",   "Smith",     "john.smith@alsafe.com");
        registerAirTransportCollaborator("atc1", PASSWORD1, "Sofia",  "Martins",  "sofia.martins@alsafe.com");
        registerAirTransportCollaborator("atc2", PASSWORD1, "Karl",   "Muller",   "karl.muller@alsafe.com");
        registerFlightControlOperator(   "fco1", PASSWORD1, "Ana",    "Costa",    "ana.costa@alsafe.com");
        registerWeatherPerson(           "weather1", PASSWORD1, "Pedro", "Santos", "pedro.santos@alsafe.com");
        return true;
    }

    private void registerBackofficeOperator(final String username, final String password,
            final String firstName, final String lastName, final String email) {
        final Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.BACKOFFICE_OPERATOR);
        registerUser(username, password, firstName, lastName, email, roles);
    }

    private void registerPilot(final String username, final String password,
            final String firstName, final String lastName, final String email) {
        final Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.PILOT);
        registerUser(username, password, firstName, lastName, email, roles);
    }

    private void registerFlightControlOperator(final String username, final String password,
            final String firstName, final String lastName, final String email) {
        final Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.FLIGHT_CONTROL_OPERATOR);
        registerUser(username, password, firstName, lastName, email, roles);
    }

    private void registerWeatherPerson(final String username, final String password,
            final String firstName, final String lastName, final String email) {
        final Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.WEATHER_PERSON);
        registerUser(username, password, firstName, lastName, email, roles);
    }

    private void registerAirTransportCollaborator(final String username, final String password,
            final String firstName, final String lastName, final String email) {
        final Set<Role> roles = new HashSet<>();
        roles.add(AlSafeRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        registerUser(username, password, firstName, lastName, email, roles);
    }
}
