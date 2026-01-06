package com.capgemini.digitalgold.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionHistoryDto {
    private Integer id;
    private Integer userId;
    private Integer branchId;
    private String transactionType;
    private String transactionStatus;
    private BigDecimal quantity;
    private BigDecimal amount;
    private LocalDateTime createdAt;
}
