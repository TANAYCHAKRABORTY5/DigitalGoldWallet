package com.capgemini.digitalgold.converters;

import com.capgemini.digitalgold.entity.PaymentTransactionType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class PaymentTransactionTypeConverter implements AttributeConverter<PaymentTransactionType, String> {

    @Override
    public String convertToDatabaseColumn(PaymentTransactionType attribute) {
        if (attribute == null) return null;
        switch (attribute) {
            case CREDITED_TO_WALLET: return "Credited to wallet";
            case DEBITED_FROM_WALLET: return "Debited from wallet";
            default: throw new IllegalArgumentException("Unknown PaymentTransactionType: " + attribute);
        }
    }

    @Override
    public PaymentTransactionType convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        switch (dbData) {
            case "Credited to wallet": return PaymentTransactionType.CREDITED_TO_WALLET;
            case "Debited from wallet": return PaymentTransactionType.DEBITED_FROM_WALLET;
            default: throw new IllegalArgumentException("Unknown DB value: " + dbData);
        }
    }
}