package eapli.exemplo.collaboratormanagement.dto;

import eapli.framework.representations.dto.DTO;

/**
 * DTO criado para extrair e transportar apenas a informação essencial do Agregado Collaborator.
 * Como mandam as regras arquiteturais da EAPLI framework, operações de leitura e reporting
 * devem instanciar DTOs diretamente em JPQL e entregá-los à UI. Isto previne problemas
 * com LazyLoading, evita sobrecarga de memória (ao não trazer a Entidade completa) e protege
 * as regras de negócio de mutações indevidas na Camada de Apresentação.
 */
@DTO
public class CollaboratorDTO {

    public final String systemUsername;
    public final String positionTitle;

    public CollaboratorDTO(final String systemUsername, final String positionTitle) {
        this.systemUsername = systemUsername;
        this.positionTitle = positionTitle;
    }

    @Override
    public String toString() {
        return systemUsername + " (" + positionTitle + ")";
    }
}
