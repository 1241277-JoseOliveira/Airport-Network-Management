package eapli.exemplo.weathermanagement.application;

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
     *
     * @param source the input stream to read from
     * @return a non-null, possibly empty list of WeatherData instances
     * @throws IOException if an I/O error occurs while reading the source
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
