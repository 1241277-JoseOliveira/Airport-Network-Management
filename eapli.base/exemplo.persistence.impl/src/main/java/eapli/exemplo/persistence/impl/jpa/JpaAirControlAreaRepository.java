package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;

/**
 * Implementação JPA do repositório de Air Control Areas.
 */
class JpaAirControlAreaRepository extends BaseJpaRepositoryBase<AirControlArea, Long, Long>
        implements AirControlAreaRepository {

    JpaAirControlAreaRepository(final String puname) {
        super(puname, "id");
    }

    JpaAirControlAreaRepository() {
        super("id");
    }
}
