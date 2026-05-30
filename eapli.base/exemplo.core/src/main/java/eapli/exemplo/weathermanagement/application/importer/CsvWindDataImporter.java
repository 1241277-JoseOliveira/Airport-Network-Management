package eapli.exemplo.weathermanagement.application.importer;

import eapli.exemplo.weathermanagement.domain.AltitudeSlot;
import eapli.exemplo.weathermanagement.domain.GeographicSegment;
import eapli.exemplo.weathermanagement.domain.TimeWindow;
import eapli.exemplo.weathermanagement.domain.WindRecord;
import eapli.exemplo.weathermanagement.domain.WindVector;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV implementation of {@link WindDataImporter}.
 *
 * <p>Expected CSV header (always skipped):
 * <pre>
 * ACA,Lat.,Long.,Lat.,Long.,Alt_inf (ft),Alt_Sup (ft),Direction (degree),Value (knot),Day,Star,End
 * </pre>
 *
 * <p>Column index mapping:
 * <ol start="0">
 *   <li>ACA code</li>
 *   <li>start latitude</li>
 *   <li>start longitude</li>
 *   <li>end latitude</li>
 *   <li>end longitude</li>
 *   <li>min altitude (ft)</li>
 *   <li>max altitude (ft)</li>
 *   <li>wind direction (degrees)</li>
 *   <li>wind speed (knots)</li>
 *   <li>date (M/d/yyyy)</li>
 *   <li>start time (H:mm)</li>
 *   <li>end time (H:mm)</li>
 * </ol>
 *
 * <p>Parsing rules:
 * <ul>
 *   <li>Columns are split with a quote-aware regex.</li>
 *   <li>Quoted values have their quotes stripped and commas replaced by dots
 *       before numeric parsing (e.g. {@code "43,840454"} → {@code 43.840454}).</li>
 *   <li>Invalid lines are logged at WARN and skipped; they do not abort the import.</li>
 * </ul>
 */
public class CsvWindDataImporter implements WindDataImporter {

    private static final Logger LOGGER = LogManager.getLogger(CsvWindDataImporter.class);

    /** Regex that splits on commas not enclosed in double-quotes. */
    private static final String CSV_SPLIT_REGEX =
            ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";

    private static final int EXPECTED_FIELDS = 12;

    private static final DateTimeFormatter DATE_FMT  = DateTimeFormatter.ofPattern("M/d/yyyy");
    private static final DateTimeFormatter TIME_FMT  = DateTimeFormatter.ofPattern("H:mm");

    private final String sourceFileName;

    /**
     * Creates a new importer for a specific source file.
     *
     * @param sourceFileName the file name without extension or path
     *                       (e.g. {@code "CW_WeatherData_v0"})
     */
    public CsvWindDataImporter(final String sourceFileName) {
        if (sourceFileName == null || sourceFileName.isBlank()) {
            throw new IllegalArgumentException("sourceFileName must not be null or blank.");
        }
        this.sourceFileName = sourceFileName;
    }

    @Override
    public String supportedFormat() {
        return "CSV";
    }

    @Override
    public List<WindRecord> importFrom(final InputStream source) throws IOException {
        final List<WindRecord> records = new ArrayList<>();

        try (final BufferedReader reader =
                     new BufferedReader(new InputStreamReader(source))) {

            // First line is always the header — discard
            if (reader.readLine() == null) {
                return records;
            }

            String line;
            while ((line = reader.readLine()) != null) {
                final String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                try {
                    records.add(parseLine(trimmed));
                } catch (final Exception e) {
                    LOGGER.warn("Skipping invalid CSV line [{}]: {}", trimmed, e.getMessage());
                }
            }
        }

        return records;
    }

    // -------------------------------------------------------------------------
    // private helpers
    // -------------------------------------------------------------------------

    private WindRecord parseLine(final String line) {
        final String[] parts = line.split(CSV_SPLIT_REGEX, -1);
        if (parts.length != EXPECTED_FIELDS) {
            throw new IllegalArgumentException(
                    "Expected " + EXPECTED_FIELDS + " fields, got " + parts.length);
        }

        final String acaCode    = cleanString(parts[0]);
        final double startLat   = parseDouble(parts[1]);
        final double startLon   = parseDouble(parts[2]);
        final double endLat     = parseDouble(parts[3]);
        final double endLon     = parseDouble(parts[4]);
        final int    minFeet    = Integer.parseInt(cleanString(parts[5]));
        final int    maxFeet    = Integer.parseInt(cleanString(parts[6]));
        final double direction  = parseDouble(parts[7]);
        final double speedKnots = parseDouble(parts[8]);
        final LocalDate date    = LocalDate.parse(cleanString(parts[9]),  DATE_FMT);
        final LocalTime start   = LocalTime.parse(cleanString(parts[10]), TIME_FMT);
        final LocalTime end     = LocalTime.parse(cleanString(parts[11]), TIME_FMT);

        final GeographicSegment segment     = new GeographicSegment(startLat, startLon, endLat, endLon);
        final AltitudeSlot      altSlot     = new AltitudeSlot(minFeet, maxFeet);
        final WindVector        wind        = new WindVector(direction, speedKnots);
        final TimeWindow        timeWindow  = new TimeWindow(date, start, end);

        return new WindRecord(acaCode, sourceFileName, segment, altSlot, wind, timeWindow);
    }

    /**
     * Strips surrounding double-quotes and whitespace from a CSV field value.
     */
    private static String cleanString(final String raw) {
        String s = raw.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1).trim();
        }
        return s;
    }

    /**
     * Parses a double from a CSV field, handling Portuguese decimal notation
     * (comma as decimal separator) by replacing commas with dots after
     * stripping quotes.
     */
    private static double parseDouble(final String raw) {
        final String clean = cleanString(raw).replace(',', '.');
        return Double.parseDouble(clean);
    }
}
