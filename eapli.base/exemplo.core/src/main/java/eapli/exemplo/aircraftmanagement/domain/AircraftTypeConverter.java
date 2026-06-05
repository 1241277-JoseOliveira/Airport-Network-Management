package eapli.exemplo.aircraftmanagement.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class AircraftTypeConverter implements AttributeConverter<AircraftType, String> {

    @Override
    public String convertToDatabaseColumn(AircraftType attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.name();
    }

    @Override
    public AircraftType convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return AircraftType.valueOf(dbData);
    }
}
