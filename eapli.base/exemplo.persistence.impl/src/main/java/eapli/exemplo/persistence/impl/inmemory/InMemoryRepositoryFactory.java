/*
 * Copyright (c) 2013-2024 the original author or authors.
 *
 * MIT License
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
 * associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute,
 * sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or
 * substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
 * NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.flightplanmanagement.repositories.FlightRouteRepository;
import eapli.exemplo.infrastructure.persistence.RepositoryFactory;
import eapli.exemplo.usermanagement.domain.AlSafeRoles;
import eapli.exemplo.usermanagement.domain.UserBuilderHelper;
import eapli.exemplo.usermanagement.repositories.AlSafeUserRepository;
import eapli.exemplo.utentemanagement.repositories.SignupRequestRepository;
import eapli.exemplo.utentemanagement.repositories.UtenteRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.infrastructure.authz.repositories.impl.inmemory.InMemoryUserRepository;
import eapli.exemplo.pilotmanagement.repositories.PilotRepository;
import eapli.exemplo.weathermanagement.repositories.WindRecordRepository;

/**
 *
 * Created by nuno on 20/03/16.
 */
public class InMemoryRepositoryFactory implements RepositoryFactory {

	@Override
	public UserRepository users(final TransactionalContext tx) {
		final var repo = new InMemoryUserRepository();
		// ensure we have at least a power user to be able to use the application
		final var userBuilder = UserBuilderHelper.builder();
		userBuilder.withUsername("poweruser").withPassword("Password1").withName("joe", "power")
				.withEmail("joe@email.org").withRoles(AlSafeRoles.POWER_USER);
		final var newUser = userBuilder.build();
		repo.save(newUser);
		return repo;
	}

	@Override
	public UserRepository users() {
		return users(null);
	}

	@Override
	public UtenteRepository utentes(final TransactionalContext tx) {

		return new InMemoryUtenteRepository();
	}

	@Override
	public UtenteRepository utentes() {
		return utentes(null);
	}

	@Override
	public SignupRequestRepository signupRequests() {
		return signupRequests(null);
	}

	@Override
	public SignupRequestRepository signupRequests(final TransactionalContext tx) {
		return new InMemorySignupRequestRepository();
	}

	@Override
	public TransactionalContext newTransactionalContext() {
		// in memory does not support transactions...
		return null;
	}

	@Override
	public AirportRepository airports(final TransactionalContext tx) {
		return new InMemoryAirportRepository();
	}

	@Override
	public AirportRepository airports() {
		return airports(null);
	}

	@Override
	public AirTransportCompanyRepository companies(final TransactionalContext tx) {
		return new InMemoryAirTransportCompanyRepository();
	}

	@Override
	public AirTransportCompanyRepository companies() {
		return companies(null);
	}

    @Override
    public AlSafeUserRepository alSafeUsers() {
        return new InMemoryAlSafeUserRepository();
    }

    @Override
    public AircraftModelRepository aircraftModels() {
        return new InMemoryAircraftModelRepository();
    }

    @Override
    public eapli.exemplo.aircraftmanagement.repositories.AircraftEngineModelRepository aircraftEngineModels() {
        return new InMemoryAircraftEngineModelRepository();
    }

    @Override
    public FlightPlanRepository flightPlans() {
        return new InMemoryFlightPlanRepository();
    }

	@Override
	public FlightRouteRepository flightRoutes() {
		return new InMemoryFlightRouteRepository();
	}

    @Override
    public CollaboratorRepository collaborators() {
        return new InMemoryCollaboratorRepository(users());
    }

    @Override
    public AircraftRepository aircrafts() {
        return new InMemoryAircraftRepository();
    }

    @Override
    public AirTransportCompanyRepository airTransportCompanies() {
        return null;
    }

    @Override
    public AirControlAreaRepository airControlAreas() {
        return new InMemoryAirControlAreaRepository();
    }

    @Override
    public eapli.exemplo.weathermanagement.repositories.WeatherDataRepository weatherData() {
        return new InMemoryWeatherDataRepository();
    }

    @Override
    public eapli.exemplo.flightmanagement.repositories.FlightRepository flights() {
        return new InMemoryFlightRepository();
    }

    @Override
    public PilotRepository pilots() {
        return new InMemoryPilotRepository();
    }

    @Override
    public WindRecordRepository windRecords() {
        return new InMemoryWindRecordRepository();
    }

    @Override
    public eapli.exemplo.reporting.repositories.ReportingRepository reporting() {
        return new InMemoryReportingRepository();
    }

    @Override
    public eapli.exemplo.reporting.repositories.ReportDataStrategy<eapli.exemplo.reporting.dto.MonthlyStatsDTO> reportDataStrategy() {
        return null; // Not implemented in memory for now
    }
}
