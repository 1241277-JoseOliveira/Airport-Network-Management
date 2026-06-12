package eapli.exemplo.weathermanagement.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PrecipitationTypeConverter implements AttributeConverter<PrecipitationType, String> {

    @Override
    public String convertToDatabaseColumn(PrecipitationType attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.name();
    }

    @Override
    public PrecipitationType convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return PrecipitationType.valueOf(dbData);
    }
}
