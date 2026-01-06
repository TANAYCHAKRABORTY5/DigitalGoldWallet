package com.capgemini.digitalgold.converters;

import com.capgemini.digitalgold.entity.TransactionType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class TransactionTypeConverter implements AttributeConverter<TransactionType, String> {

    @Override
    public String convertToDatabaseColumn(TransactionType attribute) {
        if (attribute == null) return null;
        switch (attribute) {
            case BUY: return "Buy";
            case SELL: return "Sell";
            case CONVERT_TO_PHYSICAL: return "Convert to Physical";
            default: throw new IllegalArgumentException("Unknown TransactionType: " + attribute);
        }
    }

    @Override
    public TransactionType convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        switch (dbData) {
            case "Buy": return TransactionType.BUY;
            case "Sell": return TransactionType.SELL;
            case "Convert to Physical": return TransactionType.CONVERT_TO_PHYSICAL;
            default: throw new IllegalArgumentException("Unknown DB value: " + dbData);
        }
    }
}