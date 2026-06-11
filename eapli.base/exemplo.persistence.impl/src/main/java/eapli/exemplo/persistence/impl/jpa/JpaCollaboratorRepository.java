package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.Application;
import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO;
import eapli.exemplo.collaboratormanagement.dto.CustomerDTO;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.Optional;

public class JpaCollaboratorRepository
        extends JpaAutoTxRepository<Collaborator, Long, Long>
        implements CollaboratorRepository {

    public JpaCollaboratorRepository(final TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaCollaboratorRepository(final String puname) {
        super(puname, Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public Iterable<CustomerDTO> findCustomersWithCollaborators() {
        // Query de reporting pura: Agrupa os referenceIds e retorna os DTOs
        // Evita carregar o Agregado Collaborator.
        final TypedQuery<CustomerDTO> q = entityManager().createQuery(
                "SELECT new eapli.exemplo.collaboratormanagement.dto.CustomerDTO(c.employer.referenceId) " +
                "FROM Collaborator c GROUP BY c.employer.referenceId", 
                CustomerDTO.class);
        return q.getResultList();
    }

    @Override
    public Iterable<CollaboratorDTO> activeCollaboratorsOfCustomer(String customerId) {
        // Regra de EAPLI: Instanciação nativa do DTO no SELECT para evitar problemas de N+1
        // e impedir exposição de lógicas de negócio (Aggregates) à interface.
        final TypedQuery<CollaboratorDTO> q = entityManager().createQuery(
                "SELECT new eapli.exemplo.collaboratormanagement.dto.CollaboratorDTO(" +
                "c.systemUsername, c.position.title, c.contact.email, c.contact.phoneNumber) " +
                "FROM Collaborator c " +
                "WHERE c.employer.referenceId = :customerId AND c.isActive.isActive = true " +
                "AND EXISTS (SELECT u FROM SystemUser u WHERE CAST(u.username AS string) = c.systemUsername AND u.active = true)",
                CollaboratorDTO.class);
        q.setParameter("customerId", customerId);
        return q.getResultList();
    }

    @Override
    public Iterable<CustomerDTO> findCustomersWithActiveCollaborators() {
        final TypedQuery<CustomerDTO> q = entityManager().createQuery(
                "SELECT new eapli.exemplo.collaboratormanagement.dto.CustomerDTO(c.employer.referenceId) " +
                "FROM Collaborator c WHERE c.isActive.isActive = true GROUP BY c.employer.referenceId",
                CustomerDTO.class);
        return q.getResultList();
    }

    @Override
    public Optional<Collaborator> findActiveByUsernameAndCustomer(final String systemUsername, final String customerId) {
        final TypedQuery<Collaborator> q = entityManager().createQuery(
                "SELECT c FROM Collaborator c " +
                "WHERE c.systemUsername = :username AND c.employer.referenceId = :customerId AND c.isActive.isActive = true",
                Collaborator.class);
        q.setParameter("username", systemUsername);
        q.setParameter("customerId", customerId);
        try {
            return Optional.of(q.getSingleResult());
        } catch (final NoResultException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Collaborator> findByUsername(final String systemUsername) {
        final TypedQuery<Collaborator> q = entityManager().createQuery(
                "SELECT c FROM Collaborator c " +
                "WHERE c.systemUsername = :username AND c.isActive.isActive = true",
                Collaborator.class);
        q.setParameter("username", systemUsername);
        try {
            return Optional.of(q.getSingleResult());
        } catch (final NoResultException e) {
            return Optional.empty();
        }
    }
}