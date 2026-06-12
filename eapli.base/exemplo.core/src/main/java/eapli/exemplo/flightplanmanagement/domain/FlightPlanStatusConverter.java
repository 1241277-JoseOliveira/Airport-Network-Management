package eapli.exemplo.flightplanmanagement.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class FlightPlanStatusConverter implements AttributeConverter<FlightPlanStatus, String> {

    @Override
    public String convertToDatabaseColumn(FlightPlanStatus attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.name();
    }

    @Override
    public FlightPlanStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return FlightPlanStatus.valueOf(dbData);
    }
}
