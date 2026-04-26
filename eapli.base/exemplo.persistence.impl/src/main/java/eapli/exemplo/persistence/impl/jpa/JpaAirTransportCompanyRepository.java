package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.exemplo.companymanagement.repositories.AirTransportCompanyRepository;

/**
 * JPA implementation of {@link AirTransportCompanyRepository}.
 * Extends the project's {@link BaseJpaRepositoryBase} which wraps
 * {@code JpaTransactionalRepository} with the application's persistence unit.
 *
 * @author US060
 */
class JpaAirTransportCompanyRepository
        extends BaseJpaRepositoryBase<AirTransportCompany, IataCode, IataCode>
        implements AirTransportCompanyRepository {

    JpaAirTransportCompanyRepository(final String puname) {
        super(puname, "iataCode");
    }

    JpaAirTransportCompanyRepository() {
        super("iataCode");
    }
}
