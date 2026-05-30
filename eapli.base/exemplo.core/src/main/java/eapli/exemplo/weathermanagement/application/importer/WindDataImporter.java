package eapli.exemplo.weathermanagement.application.importer;

import eapli.exemplo.weathermanagement.domain.WindRecord;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Strategy interface for importing bulk wind data records from an external source.
 *
 * <p>Each implementation handles a specific file format. Invalid records must be
 * silently skipped (logged at WARN level) rather than aborting the full import.
 */
public interface WindDataImporter {

    /**
     * Parses the given input stream and returns a list of {@link WindRecord} instances.
     *
     * <p>Invalid lines are skipped and logged; the caller receives a (possibly empty)
     * list of the records that were successfully parsed.
     *
     * @param source the input stream to parse; the caller is responsible for closing it
     * @return a non-null, possibly empty list of successfully parsed WindRecord instances
     * @throws IOException if an unrecoverable I/O error occurs while reading the source
     */
    List<WindRecord> importFrom(InputStream source) throws IOException;

    /**
     * Returns a short format identifier (e.g. {@code "CSV"}).
     *
     * @return a non-null, non-empty format string
     */
    String supportedFormat();
}
