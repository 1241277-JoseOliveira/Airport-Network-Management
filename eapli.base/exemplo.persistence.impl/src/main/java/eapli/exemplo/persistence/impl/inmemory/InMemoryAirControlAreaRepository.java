package eapli.exemplo.persistence.impl.inmemory;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.exemplo.aircontrolarea.repositories.AirControlAreaRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

/**
 * Implementação em memória do repositório de Air Control Areas.
 * Usada para testes e para garantir que o build compila sem uma BD real.
 */
public class InMemoryAirControlAreaRepository extends InMemoryDomainRepository<AirControlArea, Long>
        implements AirControlAreaRepository {

    static {
        InMemoryInitializer.init();
    }
}
