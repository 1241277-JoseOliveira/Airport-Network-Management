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
package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.Application;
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
import eapli.exemplo.infrastructure.persistence.RepositoryFactory;
import eapli.exemplo.usermanagement.repositories.AlSafeUserRepository;
import eapli.exemplo.utentemanagement.repositories.SignupRequestRepository;
import eapli.exemplo.weathermanagement.repositories.WeatherDataRepository;
import eapli.exemplo.weathermanagement.repositories.WindRecordRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.infrastructure.authz.repositories.impl.jpa.JpaAutoTxUserRepository;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import eapli.exemplo.pilotmanagement.repositories.PilotRepository;


/**
 *
 * Created by nuno on 21/03/16.
 */
public class JpaRepositoryFactory implements RepositoryFactory {

    @Override
    public UserRepository users(final TransactionalContext autoTx) {
        return new JpaAutoTxUserRepository(autoTx);
    }

    @Override
    public UserRepository users() {
        return new JpaAutoTxUserRepository(Application.settings().getPersistenceUnitName(),
                Application.settings().getExtendedPersistenceProperties());
    }

    @Override
    public JpaClientUserRepository utentes(final TransactionalContext autoTx) {
        return new JpaClientUserRepository(autoTx);
    }

    @Override
    public JpaClientUserRepository utentes() {
        return new JpaClientUserRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public SignupRequestRepository signupRequests(final TransactionalContext autoTx) {
        return new JpaSignupRequestRepository(autoTx);
    }

    @Override
    public SignupRequestRepository signupRequests() {
        return new JpaSignupRequestRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public TransactionalContext newTransactionalContext() {
        return JpaAutoTxRepository.buildTransactionalContext(Application.settings().getPersistenceUnitName(),
                Application.settings().getExtendedPersistenceProperties());
    }

    @Override
    public AirportRepository airports(final TransactionalContext autoTx) {
        return new JpaAirportRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public AirportRepository airports() {
        return new JpaAirportRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public AirTransportCompanyRepository companies(final TransactionalContext autoTx) {
        return new JpaAirTransportCompanyRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public AirTransportCompanyRepository companies() {
        return new JpaAirTransportCompanyRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public AlSafeUserRepository alSafeUsers() { return new JpaAlSafeUserRepository(); }

    @Override
    public AircraftModelRepository aircraftModels() { return new JpaAircraftModelRepository(); }

    @Override
    public AircraftEngineModelRepository aircraftEngineModels() { return new JpaAircraftEngineModelRepository(Application.settings().getPersistenceUnitName()); }

    @Override
    public FlightPlanRepository flightPlans() { return new JpaFlightPlanRepository(); }

    @Override
    public FlightRouteRepository flightRoutes() { return new JpaFlightRouteRepository(); }

    @Override
    public CollaboratorRepository collaborators() {
        return new JpaCollaboratorRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public AircraftRepository aircrafts() {
        return new JpaAircraftRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public AirTransportCompanyRepository airTransportCompanies() {
        return null;
    }

    @Override
    public AirControlAreaRepository airControlAreas() {
        return new JpaAirControlAreaRepository();
    }

    @Override
    public WeatherDataRepository weatherData() {
        return new JpaWeatherDataRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public FlightRepository flights() {
        return new JpaFlightRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public PilotRepository pilots() {
        return new JpaPilotRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public WindRecordRepository windRecords() {
        return new JpaWindRecordRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public eapli.exemplo.reporting.repositories.ReportingRepository reporting() {
        return new JpaReportingRepository(Application.settings().getPersistenceUnitName());
    }

    @Override
    public eapli.exemplo.reporting.repositories.ReportDataStrategy<eapli.exemplo.reporting.dto.MonthlyStatsDTO> reportDataStrategy() {
        return new JpaMonthlyDataStrategy(airports(), flights(), flightPlans());
    }
}
