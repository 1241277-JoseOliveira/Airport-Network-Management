package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.airportmanagement.domain.IataCode;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;

class JpaAirportRepository extends BaseJpaRepositoryBase<Airport, IataCode, IataCode> implements AirportRepository {
    JpaAirportRepository(String puname) { super(puname, "iataCode"); }
    JpaAirportRepository(String puname, java.util.Map<String, Object> properties) { super(puname, properties, "iataCode"); }
    JpaAirportRepository() { super("iataCode"); }
}