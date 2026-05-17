package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.airportmanagement.domain.*;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.aircontrolarea.domain.AreaCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * US052 — JPA integration tests for {@link JpaAirportRepository}.
 */
class JpaAirportRepositoryIntegrationTest extends JpaIntegrationTestSupport {

    private AirportRepository repository;

    @BeforeEach
    void setUp() {
        repository = createAirportRepository();
        clearAirports(repository);
    }

    @Test
    void ensureAirportIsPersistedAndRetrievedByIata() {
        final Airport airport = buildAirport("OPO", "LPPR", "EUR01");

        repository.save(airport);

        final Airport found = repository.ofIdentity(new IataCode("OPO")).orElseThrow();

        assertEquals("LPPR", found.icaoCode().toString());
        assertEquals("EUR01", found.areaCode().toString());
        assertEquals(100.0, found.elevation().meters(), 0.0001);
        assertEquals(41.0, found.coordinates().latitude(), 0.0001);
        assertEquals(-8.0, found.coordinates().longitude(), 0.0001);
    }

    @Test
    void ensureDuplicateIataCodeIsRejected() {
        repository.save(buildAirport("OPO", "LPPR", "EUR01"));

        assertThrows(RuntimeException.class, () ->
                repository.save(buildAirport("OPO", "LPPT", "EUR01")));
    }

    @Test
    void ensureDuplicateIcaoCodeIsRejected() {
        repository.save(buildAirport("OPO", "LPPR", "EUR01"));

        assertThrows(RuntimeException.class, () ->
                repository.save(buildAirport("LIS", "LPPR", "EUR01")));
    }

    @Test
    void ensureDifferentAirportsCanCoexist() {
        repository.save(buildAirport("OPO", "LPPR", "EUR01"));
        repository.save(buildAirport("LIS", "LPPT", "EUR01"));

        assertEquals(2, repository.count());
    }

    private static Airport buildAirport(final String iata, final String icao, final String areaCode) {
        return new Airport(
                new IataCode(iata),
                new IcaoCode(icao),
                new AirportLocation("Test Airport", "Test Town", new CountryCode("PT")),
                new Coordinates(41.0, -8.0),
                new Elevation(100.0),
                new AreaCode(areaCode));
    }
}
