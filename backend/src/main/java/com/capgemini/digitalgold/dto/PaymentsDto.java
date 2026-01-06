package com.capgemini.digitalgold.dto;

import com.capgemini.digitalgold.entity.PaymentMethod;
import com.capgemini.digitalgold.entity.PaymentStatus;
import com.capgemini.digitalgold.entity.PaymentTransactionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentsDto {
    private Integer id;
    private Integer userId;  // instead of Users entity
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private PaymentTransactionType paymentTransactionType;
    private PaymentStatus paymentStatus;
    private LocalDateTime createdAt;
}