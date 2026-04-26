package eapli.exemplo.companymanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link AirTransportCompany} aggregate root.
 * Covers creation, preconditions, identity, sameAs, equals/hashCode, accessors, and toString.
 */
class AirTransportCompanyTest {

    // ── Helper constants ─────────────────────────
    private static final IataCode IATA_TP = new IataCode("TP");
    private static final IcaoCode ICAO_TAP = new IcaoCode("TAP");
    private static final String DESIGNATION = "TAP Air Portugal";

    private static final IataCode IATA_BA = new IataCode("BA");
    private static final IcaoCode ICAO_BAW = new IcaoCode("BAW");
    private static final String DESIGNATION_BA = "British Airways";

    // ──────────────────────────────────────────────
    // Successful creation
    // ──────────────────────────────────────────────

    @Test
    void ensureValidCompanyIsCreatedSuccessfully() {
        final AirTransportCompany company = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        assertNotNull(company);
    }

    @Test
    void ensureIdentityReturnsIataCode() {
        final AirTransportCompany company = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        assertEquals(IATA_TP, company.identity());
    }

    @Test
    void ensureIcaoCodeAccessorReturnsCorrectValue() {
        final AirTransportCompany company = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        assertEquals(ICAO_TAP, company.icaoCode());
    }

    @Test
    void ensureDesignationAccessorReturnsCorrectValue() {
        final AirTransportCompany company = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        assertEquals(DESIGNATION, company.designation());
    }

    // ──────────────────────────────────────────────
    // Precondition failures
    // ──────────────────────────────────────────────

    @Test
    void ensureNullIataCodeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new AirTransportCompany(null, ICAO_TAP, DESIGNATION));
    }

    @Test
    void ensureNullIcaoCodeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new AirTransportCompany(IATA_TP, null, DESIGNATION));
    }

    @Test
    void ensureNullDesignationIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new AirTransportCompany(IATA_TP, ICAO_TAP, null));
    }

    @Test
    void ensureEmptyDesignationIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new AirTransportCompany(IATA_TP, ICAO_TAP, ""));
    }

    // ──────────────────────────────────────────────
    // sameAs
    // ──────────────────────────────────────────────

    @Test
    void ensureSameAsReturnsTrueForIdenticalData() {
        final AirTransportCompany a = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        final AirTransportCompany b = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        assertTrue(a.sameAs(b));
    }

    @Test
    void ensureSameAsReturnsTrueForSameInstance() {
        final AirTransportCompany a = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        assertTrue(a.sameAs(a));
    }

    @Test
    void ensureSameAsReturnsFalseWhenIataCodeDiffers() {
        final AirTransportCompany a = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        final AirTransportCompany b = new AirTransportCompany(IATA_BA, ICAO_TAP, DESIGNATION);
        assertFalse(a.sameAs(b));
    }

    @Test
    void ensureSameAsReturnsFalseWhenIcaoCodeDiffers() {
        final AirTransportCompany a = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        final AirTransportCompany b = new AirTransportCompany(IATA_TP, ICAO_BAW, DESIGNATION);
        assertFalse(a.sameAs(b));
    }

    @Test
    void ensureSameAsReturnsFalseWhenDesignationDiffers() {
        final AirTransportCompany a = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        final AirTransportCompany b = new AirTransportCompany(IATA_TP, ICAO_TAP, "Another Name");
        assertFalse(a.sameAs(b));
    }

    @Test
    void ensureSameAsReturnsFalseForDifferentType() {
        final AirTransportCompany a = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        assertFalse(a.sameAs("not a company"));
    }

    @Test
    void ensureSameAsReturnsFalseForNull() {
        final AirTransportCompany a = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        assertFalse(a.sameAs(null));
    }

    // ──────────────────────────────────────────────
    // equals / hashCode  (DomainEntities-based)
    // ──────────────────────────────────────────────

    @Test
    void ensureEqualsByIdentity() {
        final AirTransportCompany a = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        final AirTransportCompany b = new AirTransportCompany(IATA_TP, ICAO_BAW, DESIGNATION_BA);
        assertEquals(a, b, "Entities with the same identity should be equal");
    }

    @Test
    void ensureNotEqualWhenDifferentIdentity() {
        final AirTransportCompany a = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        final AirTransportCompany b = new AirTransportCompany(IATA_BA, ICAO_BAW, DESIGNATION_BA);
        assertNotEquals(a, b);
    }

    @Test
    void ensureHashCodeConsistentWithEquals() {
        final AirTransportCompany a = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        final AirTransportCompany b = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void ensureNotEqualToNull() {
        final AirTransportCompany a = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        assertNotEquals(null, a);
    }

    @Test
    void ensureNotEqualToDifferentType() {
        final AirTransportCompany a = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        assertNotEquals("TP", a);
    }

    // ──────────────────────────────────────────────
    // toString
    // ──────────────────────────────────────────────

    @Test
    void ensureToStringContainsAllFields() {
        final AirTransportCompany company = new AirTransportCompany(IATA_TP, ICAO_TAP, DESIGNATION);
        final String result = company.toString();
        assertTrue(result.contains("TP"));
        assertTrue(result.contains("TAP"));
        assertTrue(result.contains(DESIGNATION));
    }

    // ──────────────────────────────────────────────
    // Builder
    // ──────────────────────────────────────────────

    @Test
    void ensureBuilderCreatesValidCompany() {
        final AirTransportCompany company = new AirTransportCompanyBuilder()
                .withIataCode("TP")
                .withIcaoCode("TAP")
                .withDesignation(DESIGNATION)
                .build();

        assertEquals(IATA_TP, company.identity());
        assertEquals(ICAO_TAP, company.icaoCode());
        assertEquals(DESIGNATION, company.designation());
    }

    @Test
    void ensureBuilderWithValueObjectsCreatesValidCompany() {
        final AirTransportCompany company = new AirTransportCompanyBuilder()
                .withIataCode(IATA_BA)
                .withIcaoCode(ICAO_BAW)
                .withDesignation(DESIGNATION_BA)
                .build();

        assertEquals(IATA_BA, company.identity());
        assertEquals(ICAO_BAW, company.icaoCode());
        assertEquals(DESIGNATION_BA, company.designation());
    }

    @Test
    void ensureBuilderFailsWithoutIataCode() {
        assertThrows(IllegalArgumentException.class, () ->
                new AirTransportCompanyBuilder()
                        .withIcaoCode("TAP")
                        .withDesignation(DESIGNATION)
                        .build());
    }

    @Test
    void ensureBuilderFailsWithoutIcaoCode() {
        assertThrows(IllegalArgumentException.class, () ->
                new AirTransportCompanyBuilder()
                        .withIataCode("TP")
                        .withDesignation(DESIGNATION)
                        .build());
    }

    @Test
    void ensureBuilderFailsWithoutDesignation() {
        assertThrows(IllegalArgumentException.class, () ->
                new AirTransportCompanyBuilder()
                        .withIataCode("TP")
                        .withIcaoCode("TAP")
                        .build());
    }
}
