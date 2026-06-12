package eapli.exemplo.flightplanmanagement.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class FlightTypeConverter implements AttributeConverter<FlightType, String> {

    @Override
    public String convertToDatabaseColumn(FlightType attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.name();
    }

    @Override
    public FlightType convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return FlightType.valueOf(dbData);
    }
}
