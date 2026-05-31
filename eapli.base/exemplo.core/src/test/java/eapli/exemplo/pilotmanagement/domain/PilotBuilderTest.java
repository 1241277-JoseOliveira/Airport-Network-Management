package eapli.exemplo.pilotmanagement.domain;

import eapli.exemplo.companymanagement.domain.IataCode;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link PilotBuilder} — Builder Pattern (GoF).
 * <p>
 * Validates that the fluent interface works correctly and that the build()
 * method enforces all domain invariants by delegating to the Pilot constructor.
 * </p>
 * <p>
 * Convention: All tests follow the AAA (Arrange-Act-Assert) pattern with
 * explicit section comments.
 * </p>
 *
 * @author US076
 */
class PilotBuilderTest {

    /**
     * Verifies that a fully-configured builder produces a valid Pilot
     * with all expected attributes.
     */
    @Test
    void ensureBuilderCreatesValidPilot() {
        // Arrange
        final Set<Long> models = new HashSet<>();
        models.add(1L);
        models.add(2L);
        final IataCode companyCode = IataCode.valueOf("TP");

        // Act
        final Pilot pilot = new PilotBuilder()
                .withUsername("pilot_builder_1")
                .withCompanyIataCode(companyCode)
                .withCertifiedAircraftModels(models)
                .build();

        // Assert
        assertNotNull(pilot);
        assertEquals("pilot_builder_1", pilot.systemUsername());
        assertEquals(companyCode, pilot.companyIataCode());
        assertEquals(2, pilot.certifiedAircraftModels().size());
        assertTrue(pilot.isActive());
    }

    /**
     * Verifies that the builder fails when no username is provided.
     */
    @Test
    void ensureBuilderFailsWithoutUsername() {
        // Arrange
        final Set<Long> models = new HashSet<>();
        models.add(1L);

        final PilotBuilder builder = new PilotBuilder()
                .withCompanyIataCode(IataCode.valueOf("TP"))
                .withCertifiedAircraftModels(models);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    /**
     * Verifies that the builder fails when no company IATA code is provided.
     */
    @Test
    void ensureBuilderFailsWithoutCompanyCode() {
        // Arrange
        final Set<Long> models = new HashSet<>();
        models.add(1L);

        final PilotBuilder builder = new PilotBuilder()
                .withUsername("pilot_no_company")
                .withCertifiedAircraftModels(models);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    /**
     * Verifies that the builder fails when no certified models are provided.
     */
    @Test
    void ensureBuilderFailsWithoutCertifiedModels() {
        // Arrange
        final PilotBuilder builder = new PilotBuilder()
                .withUsername("pilot_no_models")
                .withCompanyIataCode(IataCode.valueOf("TP"));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    /**
     * Verifies that the builder fails when an empty set of models is provided.
     */
    @Test
    void ensureBuilderFailsWithEmptyCertifiedModels() {
        // Arrange
        final PilotBuilder builder = new PilotBuilder()
                .withUsername("pilot_empty_models")
                .withCompanyIataCode(IataCode.valueOf("TP"))
                .withCertifiedAircraftModels(new HashSet<>());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, builder::build);
    }

    /**
     * Verifies that a Pilot built via the builder is structurally equivalent
     * to one built via the direct constructor — same invariants, same data.
     */
    @Test
    void ensureBuilderProducesEquivalentToConstructor() {
        // Arrange
        final Set<Long> models = new HashSet<>();
        models.add(5L);
        models.add(10L);
        final IataCode companyCode = IataCode.valueOf("BA");

        // Act
        final Pilot fromConstructor = new Pilot("pilot_equiv", companyCode, models);
        final Pilot fromBuilder = new PilotBuilder()
                .withUsername("pilot_equiv")
                .withCompanyIataCode(companyCode)
                .withCertifiedAircraftModels(models)
                .build();

        // Assert — both must have the same business identity and state
        assertEquals(fromConstructor.systemUsername(), fromBuilder.systemUsername());
        assertEquals(fromConstructor.companyIataCode(), fromBuilder.companyIataCode());
        assertEquals(fromConstructor.certifiedAircraftModels(), fromBuilder.certifiedAircraftModels());
        assertEquals(fromConstructor.isActive(), fromBuilder.isActive());
    }

    /**
     * Verifies that the builder takes a defensive copy of the certified models set,
     * preventing external mutation from affecting the built Pilot.
     */
    @Test
    void ensureBuilderTakesDefensiveCopyOfModels() {
        // Arrange
        final Set<Long> models = new HashSet<>();
        models.add(1L);

        final PilotBuilder builder = new PilotBuilder()
                .withUsername("pilot_defensive")
                .withCompanyIataCode(IataCode.valueOf("LH"))
                .withCertifiedAircraftModels(models);

        // Mutate the original set after passing it to the builder
        models.add(99L);

        // Act
        final Pilot pilot = builder.build();

        // Assert — the pilot should only have 1 model, not 2
        assertEquals(1, pilot.certifiedAircraftModels().size());
        assertFalse(pilot.certifiedAircraftModels().contains(99L));
    }

    /**
     * Verifies that the builder's fluent interface returns the same builder
     * instance for method chaining.
     */
    @Test
    void ensureFluentInterfaceReturnsSameBuilder() {
        // Arrange
        final PilotBuilder builder = new PilotBuilder();

        // Act
        final PilotBuilder returned = builder.withUsername("test");

        // Assert
        assertSame(builder, returned);
    }
}
