package eapli.exemplo.collaboratormanagement.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CustomerTypeConverter implements AttributeConverter<CustomerType, String> {

    @Override
    public String convertToDatabaseColumn(CustomerType attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.name();
    }

    @Override
    public CustomerType convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return CustomerType.valueOf(dbData);
    }
}
