package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.aircraftmanagement.domain.AircraftEngineModel;
import eapli.exemplo.aircraftmanagement.repositories.AircraftEngineModelRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;

import java.util.HashMap;
import java.util.Map;

public class JpaAircraftEngineModelRepository extends JpaAutoTxRepository<AircraftEngineModel, Long, Long> 
                                              implements AircraftEngineModelRepository {

    public JpaAircraftEngineModelRepository(TransactionalContext autoTx) {
        super(autoTx, "id");
    }

    public JpaAircraftEngineModelRepository(String puname) {
        super(puname, eapli.exemplo.Application.settings().getExtendedPersistenceProperties(), "id");
    }

    @Override
    public Iterable<AircraftEngineModel> findByNameAndManufacturer(String name, String manufacturer) {
        final jakarta.persistence.TypedQuery<AircraftEngineModel> query = entityManager().createQuery(
                "SELECT e FROM AircraftEngineModel e WHERE e.modelName.name = :name AND e.manufacturer.manufacturerName = :manufacturer",
                AircraftEngineModel.class);
        query.setParameter("name", name);
        query.setParameter("manufacturer", manufacturer);
        return query.getResultList();
    }
}
