package eapli.exemplo.infrastructure.bootstrapers.demo;

import eapli.exemplo.infrastructure.bootstrapers.ExemploBootstrapper;
import eapli.framework.actions.Action;
import eapli.framework.infrastructure.authz.application.AuthenticationService;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.strings.util.Strings;
import eapli.framework.validations.Invariants;

/**
 * Bootstrapping data app
 *
 * @todo avoid duplication with {@link ExemploBootstrapper}
 * @author Paulo Gandra de Sousa
 */
@SuppressWarnings("squid:S106")
public class DemoBootstrapper implements Action {

	private static final String POWERUSER_A1 = "poweruserA1";
	private static final String POWERUSER = "poweruser";

	private final AuthorizationService authz = AuthzRegistry.authorizationService();
	private final AuthenticationService authenticationService = AuthzRegistry.authenticationService();

	@Override
	public boolean execute() {
		final Action[] actions = {
				new BackofficeUsersBootstrapper(),     // 1 — SystemUsers (pilot1,2,3; atc1,2; fco1; weather1; operator1)
				new AirControlAreaBootstrapper(),      // 2 — EUR01, USA01, EUR02
				new AirportBootstrapper(),             // 3 — 21 airports across EUR01 + EUR02
				new EngineModelBootstrapper(),         // 4 — CFM56-5B, GE90-115B, Trent 700, PW4000
				new AircraftModelBootstrapper(),       // 5 — A320-200, 777-300ER, A330-300
				new AirTransportCompanyBootstrapper(), // 6 — TAP, LH, BA, AF, UX, FR
				new CollaboratorBootstrapper(),        // 7 — Collaborator aggregates
				new PilotBootstrapper(),               // 8 — Pilot domain entities (NEW)
				new UtenteBootstrapper(),              // 9 — Portal users
				new WeatherDataBootstrapper(),         // 10 — Weather records (Jan 2025 + Dec 2025)
				new ReportingDataBootstrapper(),       // 11 — Aircraft fleet + Flights
				new FlightPlanBootstrapper(),          // 12 — FlightPlans TP101..TP606 (NEW, LAST)
		};

		authenticateForBootstrapping();

		var ret = true;
		for (final Action boot : actions) {
			System.out.println("Bootstrapping " + nameOfEntity(boot) + "...");
			ret &= boot.execute();
		}
		return ret;
	}

	/**
	 * authenticate a super user to be able to register new users
	 *
	 */
	protected void authenticateForBootstrapping() {
		authenticationService.authenticate(POWERUSER, POWERUSER_A1);
		Invariants.ensure(authz.hasSession());
	}

	private String nameOfEntity(final Action boot) {
		final var name = boot.getClass().getSimpleName();
		return Strings.left(name, name.length() - "Bootstrapper".length());
	}

}
