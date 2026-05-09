package eapli.exemplo.flightplanmanagement.domain;

/**
 * Value Object (Enum) que representa o estado do ciclo de vida de um FlightPlan.
 *
 * De acordo com o modelo de domínio:
 * - DRAFT: O plano foi importado/criado mas ainda não foi validado.
 * - VALIDATED: O plano passou todas as validações (sintáticas e semânticas).
 * - APPROVED: O plano foi aprovado para execução.
 * - REJECTED: O plano foi rejeitado durante a validação ou aprovação.
 */
public enum FlightPlanStatus {

    DRAFT,
    VALIDATED,
    APPROVED,
    REJECTED
}
