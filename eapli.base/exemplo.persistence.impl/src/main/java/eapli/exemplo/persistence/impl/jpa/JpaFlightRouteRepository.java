package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.flightplanmanagement.domain.FlightRoute;
import eapli.exemplo.flightplanmanagement.repositories.FlightRouteRepository;

public class JpaFlightRouteRepository extends BaseJpaRepositoryBase<FlightRoute, Long, Long> implements FlightRouteRepository {
    JpaFlightRouteRepository(String persistenceUnitName, String identityFieldName) {
        super(persistenceUnitName, identityFieldName);
    }
    JpaFlightRouteRepository() {super("id");}
}
