package com.capgemini.digitalgold.converters;

import com.capgemini.digitalgold.entity.TransactionStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class TransactionStatusConverter implements AttributeConverter<TransactionStatus, String> {

    @Override
    public String convertToDatabaseColumn(TransactionStatus attribute) {
        if (attribute == null) return null;
        switch (attribute) {
            case SUCCESS: return "Success";
            case FAILED: return "Failed";
            default: throw new IllegalArgumentException("Unknown TransactionStatus: " + attribute);
        }
    }

    @Override
    public TransactionStatus convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        switch (dbData) {
            case "Success": return TransactionStatus.SUCCESS;
            case "Failed": return TransactionStatus.FAILED;
            default: throw new IllegalArgumentException("Unknown DB value: " + dbData);
        }
    }
}