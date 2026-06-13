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
package eapli.exemplo.infrastructure.persistence;

import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.exemplo.aircraftmanagement.repositories.AircraftEngineModelRepository;
import eapli.exemplo.aircraftmanagement.repositories.AircraftRepository;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.exemplo.flightmanagement.repositories.FlightRepository;
import eapli.exemplo.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.exemplo.flightplanmanagement.repositories.FlightRouteRepository;
import eapli.exemplo.usermanagement.repositories.AlSafeUserRepository;
import eapli.exemplo.utentemanagement.repositories.UtenteRepository;
import eapli.exemplo.utentemanagement.repositories.SignupRequestRepository;
import eapli.exemplo.weathermanagement.repositories.WeatherDataRepository;
import eapli.exemplo.weathermanagement.repositories.WindRecordRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.exemplo.pilotmanagement.repositories.PilotRepository;

/**
 * @author Paulo Gandra Sousa
 *
 */
public interface RepositoryFactory {

    /**
     * factory method to create a transactional context to use in the repositories
     *
     * @return
     */
    TransactionalContext newTransactionalContext();

    /**
     *
     * @param autoTx
     *            the transactional context to enrol
     * @return
     */
    UserRepository users(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     *
     * @return
     */
    UserRepository users();

    /**
     *
     * @param autoTx
     *            the transactional context to enroll
     * @return
     */
    UtenteRepository utentes(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     *
     * @return
     */
    UtenteRepository utentes();

    /**
     *
     * @param autoTx
     *            the transactional context to enroll
     * @return
     */
    SignupRequestRepository signupRequests(TransactionalContext autoTx);

    /**
     * repository will be created in auto transaction mode
     *
     * @return
     */
    SignupRequestRepository signupRequests();

    AirportRepository airports();

    AirportRepository airports(TransactionalContext tx);

    /**
     * repository will be created in auto transaction mode
     *
     * @return
     */
    AirTransportCompanyRepository companies();

    /**
     *
     * @param tx
     *            the transactional context to enroll
     * @return
     */
    AirTransportCompanyRepository companies(TransactionalContext tx);

    AlSafeUserRepository alSafeUsers();

    AircraftModelRepository aircraftModels();

    AircraftEngineModelRepository aircraftEngineModels();

    FlightPlanRepository flightPlans();

    FlightRouteRepository flightRoutes();

    CollaboratorRepository collaborators();

    AircraftRepository aircrafts();

    AirTransportCompanyRepository airTransportCompanies();

    AirControlAreaRepository airControlAreas();

    WeatherDataRepository weatherData();

    FlightRepository flights();

    PilotRepository pilots();

    WindRecordRepository windRecords();

    eapli.exemplo.reporting.repositories.ReportingRepository reporting();

    eapli.exemplo.reporting.repositories.ReportDataStrategy<eapli.exemplo.reporting.dto.MonthlyStatsDTO> reportDataStrategy();
}
