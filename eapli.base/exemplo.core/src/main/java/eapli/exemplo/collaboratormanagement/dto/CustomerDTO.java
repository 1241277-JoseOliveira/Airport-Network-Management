package eapli.exemplo.collaboratormanagement.dto;

import eapli.framework.representations.dto.DTO;

/**
 * DTO criado especificamente para a UI de forma a evitar passar Entidades de Domínio
 * (Aggregate Roots) diretamente para a camada de Apresentação. O padrão DTO garante
 * que o modelo se mantém isolado, especialmente em cenários de listagem (reporting).
 */
@DTO
public class CustomerDTO {

    public final String referenceId;

    public CustomerDTO(final String referenceId) {
        this.referenceId = referenceId;
    }

    @Override
    public String toString() {
        return "Customer [" + referenceId + "]";
    }
}
