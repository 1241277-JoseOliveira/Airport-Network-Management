package eapli.exemplo.pilotmanagement.repositories;

import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.pilotmanagement.domain.Pilot;
import eapli.framework.domain.repositories.DomainRepository;
import java.util.Optional;

/**
 * Repository interface for the {@link Pilot} Aggregate.
 * <p>
 * Follows the DDD Repository pattern: exposes Specialized Finders based on
 * the Ubiquitous Language rather than generic query methods. The Abstract
 * Factory pattern ({@link eapli.exemplo.infrastructure.persistence.RepositoryFactory})
 * ensures that controllers never instantiate repositories directly.
 * </p>
 *
 * @author US076 (extended from original)
 */
public interface PilotRepository extends DomainRepository<Long, Pilot> {

    /**
     * Finds a pilot by their unique system username.
     *
     * @param username the system username
     * @return an Optional containing the Pilot if found
     */
    Optional<Pilot> findByUsername(String username);

    /**
     * Specialized Finder (Ubiquitous Language): finds all pilots belonging
     * to a given air transport company, identified by its IATA code.
     * <p>
     * Design Decision: The parameter is the {@link IataCode} Value Object,
     * not a primitive String, enforcing type-safe queries at the domain level.
     * </p>
     *
     * @param companyIataCode the IATA code of the air transport company
     * @return all pilots associated with that company
     */
    Iterable<Pilot> findByCompanyIataCode(IataCode companyIataCode);
}
