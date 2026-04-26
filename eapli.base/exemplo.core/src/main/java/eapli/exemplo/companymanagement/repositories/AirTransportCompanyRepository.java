package eapli.exemplo.companymanagement.repositories;

import eapli.exemplo.companymanagement.domain.AirTransportCompany;
import eapli.exemplo.companymanagement.domain.IataCode;
import eapli.framework.domain.repositories.DomainRepository;

/**
 * Repository interface for {@link AirTransportCompany} aggregates.
 * <p>
 * The eapli.framework's {@link DomainRepository} already provides
 * {@code save()}, {@code findAll()}, {@code ofIdentity()}, {@code delete()}, etc.
 * </p>
 *
 * @author US060
 */
public interface AirTransportCompanyRepository extends DomainRepository<IataCode, AirTransportCompany> {
    // Framework already provides CRUD operations.
    // Add custom query methods here as needed (e.g. findByIcaoCode).
}
