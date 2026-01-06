package com.capgemini.digitalgold.converters;

import com.capgemini.digitalgold.entity.PaymentMethod;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class PaymentMethodConverter implements AttributeConverter<PaymentMethod, String> {

    @Override
    public String convertToDatabaseColumn(PaymentMethod attribute) {
        if (attribute == null) return null;
        switch (attribute) {
            case CREDIT_CARD: return "Credit Card";
            case DEBIT_CARD: return "Debit Card";
            case GOOGLE_PAY: return "Google Pay";
            case AMAZON_PAY: return "Amazon Pay";
            case PHONEPE: return "PhonePe";
            case PAYTM: return "Paytm";
            case BANK_TRANSFER: return "Bank Transfer";
            default: throw new IllegalArgumentException("Unknown PaymentMethod: " + attribute);
        }
    }

    @Override
    public PaymentMethod convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        switch (dbData) {
            case "Credit Card": return PaymentMethod.CREDIT_CARD;
            case "Debit Card": return PaymentMethod.DEBIT_CARD;
            case "Google Pay": return PaymentMethod.GOOGLE_PAY;
            case "Amazon Pay": return PaymentMethod.AMAZON_PAY;
            case "PhonePe": return PaymentMethod.PHONEPE;
            case "Paytm": return PaymentMethod.PAYTM;
            case "Bank Transfer": return PaymentMethod.BANK_TRANSFER;
            default: throw new IllegalArgumentException("Unknown DB value: " + dbData);
        }
    }
}