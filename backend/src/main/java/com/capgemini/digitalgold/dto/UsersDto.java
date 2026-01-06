package com.capgemini.digitalgold.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsersDto {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer userId;

    private String email;

    private String name;

    private AddressDto address;

    private BigDecimal balance;

    private LocalDateTime createdAt;

    private Set<TransactionHistoryDto> transactionHistories;

    private Set<VirtualGoldHoldingsDto>virtualGoldHoldings;

    private Set<PhysicalGoldTransactionDto>physicalGoldTransactions;

    private Set<PaymentsDto>payments;



}
