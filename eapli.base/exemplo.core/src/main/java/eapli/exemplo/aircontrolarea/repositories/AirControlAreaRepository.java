package eapli.exemplo.aircontrolarea.repositories;

import eapli.exemplo.aircontrolarea.domain.AirControlArea;
import eapli.framework.domain.repositories.DomainRepository;

/**
 * Repositório para o Aggregate Root {@link AirControlArea}.
 * A framework EAPLI já fornece os métodos save(), findAll(), ofIdentity(), delete(), etc.
 */
public interface AirControlAreaRepository extends DomainRepository<Long, AirControlArea> {
    // Métodos customizados podem ser adicionados aqui se necessário
}
