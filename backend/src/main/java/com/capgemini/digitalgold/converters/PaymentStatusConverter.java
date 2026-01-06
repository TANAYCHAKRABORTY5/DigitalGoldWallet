package com.capgemini.digitalgold.converters;

import com.capgemini.digitalgold.entity.PaymentStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class PaymentStatusConverter implements AttributeConverter<PaymentStatus, String> {

    @Override
    public String convertToDatabaseColumn(PaymentStatus attribute) {
        if (attribute == null) return null;
        switch (attribute) {
            case SUCCESS: return "Success";
            case FAILED: return "Failed";
            default: throw new IllegalArgumentException("Unknown PaymentStatus: " + attribute);
        }
    }

    @Override
    public PaymentStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        switch (dbData) {
            case "Success": return PaymentStatus.SUCCESS;
            case "Failed": return PaymentStatus.FAILED;
            default: throw new IllegalArgumentException("Unknown DB value: " + dbData);
        }
    }
}