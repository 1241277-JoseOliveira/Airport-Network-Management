package eapli.exemplo.weathermanagement.application;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Accumulates the result of a bulk weather data import operation.
 *
 * <p>Instances of this class are passed through the import pipeline so that
 * each step can record its outcome without throwing exceptions that would
 * abort the whole import.
 */
public class BulkImportResult {

    private int success;
    private int skipped;
    private int errors;
    private final List<String> errorMessages = new ArrayList<>();

    // -------------------------------------------------------------------------
    // mutators — called by the import pipeline
    // -------------------------------------------------------------------------

    /**
     * Records a successfully persisted record.
     */
    public void incrementSuccess() {
        success++;
    }

    /**
     * Records a record that was skipped because an identical entry already exists.
     */
    public void incrementSkipped() {
        skipped++;
    }

    /**
     * Records a failed record together with a human-readable reason.
     *
     * @param message a non-null description of why the record was rejected
     */
    public void addError(final String message) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Error message must not be null or blank.");
        }
        errors++;
        errorMessages.add(message);
    }

    // -------------------------------------------------------------------------
    // accessors
    // -------------------------------------------------------------------------

    /** @return the number of records successfully imported */
    public int success() {
        return success;
    }

    /** @return the number of records skipped due to duplication */
    public int skipped() {
        return skipped;
    }

    /** @return the number of records rejected due to errors */
    public int errors() {
        return errors;
    }

    /** @return an unmodifiable view of all error messages collected */
    public List<String> errorMessages() {
        return Collections.unmodifiableList(errorMessages);
    }

    // -------------------------------------------------------------------------
    // object overrides
    // -------------------------------------------------------------------------

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder();
        sb.append("BulkImportResult {")
          .append(" success=").append(success)
          .append(", skipped=").append(skipped)
          .append(", errors=").append(errors);
        if (!errorMessages.isEmpty()) {
            sb.append(", errorMessages=").append(errorMessages);
        }
        sb.append(" }");
        return sb.toString();
    }
}
