package eapli.exemplo.weathermanagement.application.importer;

import eapli.exemplo.weathermanagement.domain.WindRecord;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CsvWindDataImporter}.
 *
 * Convention: Arrange / Act / Assert (AAA).
 */
class CsvWindDataImporterTest {

    /** CSV header that is always skipped. */
    private static final String HEADER =
            "ACA,Lat.,Long.,Lat.,Long.,Alt_inf (ft),Alt_Sup (ft),Direction (degree),Value (knot),Day,Star,End\n";

    /** A valid HP-style data line (integer speed). */
    private static final String HP_LINE =
            "121,\"43,840454\",\"-9,795711\",\"40,225\",\"-7,9501\",0,1000,90,25,6/22/2026,5:00,7:30\n";

    /** A valid CW-style data line (decimal speed with comma separator). */
    private static final String CW_LINE =
            "121,\"43,840454\",\"-9,795711\",\"40,225\",\"-7,9501\",0,1000,90,\"28,75\",6/22/2026,5:00,8:15\n";

    // -------------------------------------------------------------------------
    // Constructor guard
    // -------------------------------------------------------------------------

    @Test
    void ensureNullSourceFileNameIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new CsvWindDataImporter(null));
    }

    @Test
    void ensureBlankSourceFileNameIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new CsvWindDataImporter("  "));
    }

    // -------------------------------------------------------------------------
    // Valid CSV parsing
    // -------------------------------------------------------------------------

    @Test
    void ensureValidCsvReturnsCorrectCount() throws IOException {
        // Arrange
        final String csv = HEADER + HP_LINE + CW_LINE;
        final CsvWindDataImporter importer = new CsvWindDataImporter("CW_WeatherData_v0");

        // Act
        final List<WindRecord> records = importer.importFrom(toStream(csv));

        // Assert — both lines are valid and must be returned
        assertEquals(2, records.size());
    }

    @Test
    void ensurePortugueseDecimalIsParsed() throws IOException {
        // Arrange — "28,75" should be parsed as 28.75 knots
        final String csv = HEADER + CW_LINE;
        final CsvWindDataImporter importer = new CsvWindDataImporter("CW_WeatherData_v0");

        // Act
        final List<WindRecord> records = importer.importFrom(toStream(csv));

        // Assert
        assertEquals(1, records.size());
        assertEquals(28.75, records.get(0).wind().speedKnots(), 0.001);
    }

    @Test
    void ensureHeaderIsIgnored() throws IOException {
        // Arrange — only header, no data
        final String csv = HEADER;
        final CsvWindDataImporter importer = new CsvWindDataImporter("CW_WeatherData_v0");

        // Act
        final List<WindRecord> records = importer.importFrom(toStream(csv));

        // Assert
        assertTrue(records.isEmpty());
    }

    @Test
    void ensureEmptyFileReturnsEmptyList() throws IOException {
        // Arrange — completely empty stream
        final CsvWindDataImporter importer = new CsvWindDataImporter("CW_WeatherData_v0");

        // Act
        final List<WindRecord> records = importer.importFrom(toStream(""));

        // Assert
        assertTrue(records.isEmpty());
    }

    @Test
    void ensureInvalidLineIsSkipped() throws IOException {
        // Arrange — second column is "INVALID" instead of a number
        final String badLine = "121,INVALID,\"-9,795711\",\"40,225\",\"-7,9501\",0,1000,90,25,6/22/2026,5:00,7:30\n";
        final String csv = HEADER + HP_LINE + badLine;
        final CsvWindDataImporter importer = new CsvWindDataImporter("CW_WeatherData_v0");

        // Act
        final List<WindRecord> records = importer.importFrom(toStream(csv));

        // Assert — only the valid line is returned
        assertEquals(1, records.size());
    }

    @Test
    void ensureInvalidDateIsSkipped() throws IOException {
        // Arrange — date "99/99/9999" is not a valid M/d/yyyy date
        final String badDate = "121,\"43,840454\",\"-9,795711\",\"40,225\",\"-7,9501\",0,1000,90,25,99/99/9999,5:00,7:30\n";
        final String csv = HEADER + HP_LINE + badDate;
        final CsvWindDataImporter importer = new CsvWindDataImporter("CW_WeatherData_v0");

        // Act
        final List<WindRecord> records = importer.importFrom(toStream(csv));

        // Assert — only the valid HP line is returned
        assertEquals(1, records.size());
    }

    @Test
    void ensureWrongFieldCountLineIsSkipped() throws IOException {
        // Arrange — too few columns
        final String badLine = "121,\"43,840454\",\"-9,795711\"\n";
        final String csv = HEADER + HP_LINE + badLine;
        final CsvWindDataImporter importer = new CsvWindDataImporter("CW_WeatherData_v0");

        // Act
        final List<WindRecord> records = importer.importFrom(toStream(csv));

        // Assert
        assertEquals(1, records.size());
    }

    // -------------------------------------------------------------------------
    // Source name propagation
    // -------------------------------------------------------------------------

    @Test
    void ensureDifferentSourceNamesProduceDifferentSourceFields() throws IOException {
        // Arrange — same CSV line, two different importers
        final String csv = HEADER + HP_LINE;
        final CsvWindDataImporter cwImporter = new CsvWindDataImporter("CW_WeatherData_v0");
        final CsvWindDataImporter hpImporter = new CsvWindDataImporter("HP_WeatherData_v0");

        // Act
        final List<WindRecord> cwRecords = cwImporter.importFrom(toStream(csv));
        final List<WindRecord> hpRecords = hpImporter.importFrom(toStream(csv));

        // Assert
        assertEquals("CW_WeatherData_v0", cwRecords.get(0).source());
        assertEquals("HP_WeatherData_v0", hpRecords.get(0).source());
        assertNotEquals(cwRecords.get(0).source(), hpRecords.get(0).source());
    }

    @Test
    void ensureSupportedFormatIsCsv() {
        // Arrange + Act + Assert
        assertEquals("CSV", new CsvWindDataImporter("any_source").supportedFormat());
    }

    // -------------------------------------------------------------------------
    // Speed and direction fields
    // -------------------------------------------------------------------------

    @Test
    void ensureIntegerSpeedIsParsed() throws IOException {
        // Arrange — HP line with speed=25 (no quotes)
        final String csv = HEADER + HP_LINE;
        final CsvWindDataImporter importer = new CsvWindDataImporter("HP_WeatherData_v0");

        // Act
        final List<WindRecord> records = importer.importFrom(toStream(csv));

        // Assert
        assertEquals(25.0, records.get(0).wind().speedKnots(), 0.001);
        assertEquals(90.0, records.get(0).wind().directionDeg(), 0.001);
    }

    // -------------------------------------------------------------------------
    // helpers
    // -------------------------------------------------------------------------

    private static InputStream toStream(final String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }
}
