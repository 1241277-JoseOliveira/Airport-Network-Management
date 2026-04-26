package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

/**
 * In-memory implementation of {@link AirTransportCompanyRepository}.
 * Used for integration tests and in-memory bootstrapping.
 *
 * @author US060
 */
public class InMemoryAirTransportCompanyRepository
        extends InMemoryDomainRepository<AirTransportCompany, IataCode>
        implements AirTransportCompanyRepository {

    static {
        InMemoryInitializer.init();
    }
}
