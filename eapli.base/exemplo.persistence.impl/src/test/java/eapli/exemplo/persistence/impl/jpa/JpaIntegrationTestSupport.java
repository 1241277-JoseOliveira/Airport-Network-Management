package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.airportmanagement.domain.Airport;
import eapli.exemplo.airportmanagement.repositories.AirportRepository;
import eapli.exemplo.collaboratormanagement.domain.Collaborator;
import eapli.exemplo.collaboratormanagement.repositories.CollaboratorRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

import java.util.HashMap;
import java.util.Map;

/**
 * Shared JPA integration-test setup (H2 in-memory, single persistence unit).
 */
abstract class JpaIntegrationTestSupport {

    static final String PERSISTENCE_UNIT = "eapli.exemplo";

    private static TransactionalContext transactionalContext;

    static {
        transactionalContext();
    }

    static synchronized TransactionalContext transactionalContext() {
        if (transactionalContext == null) {
            transactionalContext = JpaAutoTxRepository.buildTransactionalContext(
                    PERSISTENCE_UNIT, inMemoryJpaProperties());
        }
        return transactionalContext;
    }

    static void beginTransaction() {
        transactionalContext().beginTransaction();
    }

    static void commit() {
        transactionalContext().commit();
    }

    static void rollback() {
        if (transactionalContext != null && transactionalContext.isActive()) {
            transactionalContext.rollback();
        }
    }

    static void clearCollaboratorsAndUsers(final CollaboratorRepository collaborators,
                                           final UserRepository users) {
        beginTransaction();
        for (final Collaborator collaborator : collaborators.findAll()) {
            collaborators.delete(collaborator);
        }
        for (final SystemUser user : users.findAll()) {
            users.delete(user);
        }
        commit();
    }

    static void clearAirports(final AirportRepository airports) {
        final var existing = new java.util.ArrayList<Airport>();
        airports.findAll().forEach(existing::add);
        for (final Airport airport : existing) {
            airports.delete(airport);
        }
    }

    static AirportRepository createAirportRepository() {
        return new JpaAirportRepository(PERSISTENCE_UNIT, inMemoryJpaProperties());
    }

    static Map<String, Object> inMemoryJpaProperties() {
        final Map<String, Object> props = new HashMap<>();
        props.put("jakarta.persistence.jdbc.url", "jdbc:h2:mem:exemplo_jpa_it;DB_CLOSE_DELAY=-1");
        props.put("jakarta.persistence.jdbc.driver", "org.h2.Driver");
        props.put("jakarta.persistence.jdbc.user", "sa");
        props.put("jakarta.persistence.jdbc.password", "");
        props.put("jakarta.persistence.schema-generation.database.action", "drop-and-create");
        props.put("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        return props;
    }
}
