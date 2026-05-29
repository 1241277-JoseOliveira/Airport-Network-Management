package eapli.exemplo.weathermanagement.application.importer;

import eapli.exemplo.weathermanagement.domain.WeatherData;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Strategy interface for importing bulk weather data from an external source.
 * Each implementation is responsible for parsing a specific file format.
 */
public interface WeatherDataImporter {

    /**
     * Parses the given input stream and returns a list of WeatherData instances.
     * Implementations must silently skip invalid records and log the reason,
     * rather than aborting the entire import.
     *
     * @param source the input stream to read from; the caller is responsible for closing it
     * @return a non-null, possibly empty list of successfully parsed WeatherData instances
     * @throws IOException if an unrecoverable I/O error occurs while reading the source
     */
    List<WeatherData> importFrom(InputStream source) throws IOException;

    /**
     * Returns a short identifier for the file format supported by this importer.
     * Examples: {@code "CSV"}, {@code "JSON"}, {@code "XML"}.
     *
     * @return a non-null, non-empty format identifier
     */
    String supportedFormat();
}
