package eapli.exemplo.aircraftmanagement.repositories;

import eapli.exemplo.aircraftmanagement.domain.Aircraft;
import eapli.exemplo.aircraftmanagement.domain.AircraftRegistration;
import eapli.framework.domain.repositories.DomainRepository;

public interface AircraftRepository extends DomainRepository<AircraftRegistration, Aircraft> {
}