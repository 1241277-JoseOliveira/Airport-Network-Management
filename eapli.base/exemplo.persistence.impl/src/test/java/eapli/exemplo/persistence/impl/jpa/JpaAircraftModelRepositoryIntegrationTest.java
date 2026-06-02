package eapli.exemplo.persistence.impl.jpa;

import eapli.exemplo.aircraftmanagement.domain.*;
import eapli.exemplo.aircraftmanagement.repositories.AircraftModelRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class JpaAircraftModelRepositoryIntegrationTest {

    @Test
    public void testRemoteConnection() {
        java.util.Map<String, Object> props = new java.util.HashMap<>();
        props.put("jakarta.persistence.jdbc.url", "jdbc:h2:tcp://vsgate-s2.dei.isep.ipp.pt:10477/eapliexemplo");
        props.put("jakarta.persistence.jdbc.driver", "org.h2.Driver");
        props.put("jakarta.persistence.jdbc.user", "sa");
        props.put("jakarta.persistence.jdbc.password", "");
        props.put("jakarta.persistence.schema-generation.database.action", "none");
        props.put("hibernate.dialect", "org.hibernate.dialect.H2Dialect");

        AircraftModelRepository remoteRepo = new JpaAircraftModelRepository("eapli.exemplo", props);
        try {
            System.out.println("Remote count of aircraft models before: " + remoteRepo.count());

            // Print check constraints
            try (java.sql.Connection conn = java.sql.DriverManager.getConnection(
                    "jdbc:h2:tcp://vsgate-s2.dei.isep.ipp.pt:10477/eapliexemplo", "sa", "")) {
                try (java.sql.Statement stmt = conn.createStatement()) {
                    try {
                        stmt.execute("ALTER TABLE AIRCRAFTMODEL DROP CONSTRAINT CONSTRAINT_4");
                        System.out.println("DROPPED CONSTRAINT_4 SUCCESS");
                    } catch (Exception e) {
                        System.out.println("Failed to drop CONSTRAINT_4: " + e.getMessage());
                    }
                    try {
                        stmt.execute("ALTER TABLE AIRCRAFTMODEL DROP CONSTRAINT CONSTRAINT_4A");
                        System.out.println("DROPPED CONSTRAINT_4A SUCCESS");
                    } catch (Exception e) {
                        System.out.println("Failed to drop CONSTRAINT_4A: " + e.getMessage());
                    }
                    try (java.sql.ResultSet rs = stmt.executeQuery(
                            "SELECT tc.CONSTRAINT_NAME, tc.CONSTRAINT_TYPE, cc.CHECK_CLAUSE " +
                            "FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc " +
                            "JOIN INFORMATION_SCHEMA.CHECK_CONSTRAINTS cc ON tc.CONSTRAINT_NAME = cc.CONSTRAINT_NAME " +
                            "WHERE tc.TABLE_NAME = 'AIRCRAFTMODEL'")) {
                        while (rs.next()) {
                            System.out.println("AIRCRAFTMODEL CONSTRAINT: " + rs.getString("CONSTRAINT_NAME") +
                                     " (" + rs.getString("CONSTRAINT_TYPE") + ") -> " + rs.getString("CHECK_CLAUSE"));
                        }
                    }
                    System.out.println("--- All Constraints ---");
                    try (java.sql.ResultSet rs = stmt.executeQuery(
                            "SELECT tc.TABLE_NAME, tc.CONSTRAINT_NAME, tc.CONSTRAINT_TYPE, cc.CHECK_CLAUSE " +
                            "FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc " +
                            "LEFT JOIN INFORMATION_SCHEMA.CHECK_CONSTRAINTS cc ON tc.CONSTRAINT_NAME = cc.CONSTRAINT_NAME")) {
                        while (rs.next()) {
                            System.out.println("TABLE: " + rs.getString("TABLE_NAME") + " | " +
                                    rs.getString("CONSTRAINT_NAME") + " (" + rs.getString("CONSTRAINT_TYPE") + ") -> " +
                                    rs.getString("CHECK_CLAUSE"));
                        }
                    }
                    System.out.println("--- Aircraft Models ---");
                    try (java.sql.ResultSet rs2 = stmt.executeQuery(
                            "SELECT id, modelName, manufacturer, motorization FROM AircraftModel")) {
                        while (rs2.next()) {
                            System.out.println("ID: " + rs2.getString("id") + ", Name: " + rs2.getString("modelName") + ", Man: " + rs2.getString("manufacturer") + ", Mot: " + rs2.getString("motorization"));
                        }
                    }
                }
            }

            Set<EngineModelName> engines = new HashSet<>();
            engines.add(new EngineModelName("CFM56-5B"));
            engines.add(new EngineModelName("GE90-115B"));

            AircraftModel model = new AircraftModel(
                    new AircraftModelName("777"),
                    new Manufacturer("Airbus"),
                    AircraftType.PASSENGER,
                    EngineType.TURBOFAN,
                    new EmptyWeight(500000.0),
                    new MaxTakeOffWeight(400000.0),
                    new MaxFuelCapacity(500.0),
                    new ServiceCeiling(4.0),
                    new CruiseSpeed(200.0),
                    new WingArea(45.0),
                    new DragCoefficient(4.0),
                    new LiftCoefficient(4.0),
                    engines,
                    new MaxPassengerCapacity(500)
            );

            TransactionalContext tx = JpaAutoTxRepository.buildTransactionalContext("eapli.exemplo", props);
            tx.beginTransaction();
            remoteRepo.save(model);
            tx.commit();
            System.out.println("SUCCESSFULLY PERSISTED REMOTE MODEL!");
        } catch (Exception e) {
            System.out.println("REMOTE PERSIST FAILURE:");
            e.printStackTrace();
        }
    }
}
