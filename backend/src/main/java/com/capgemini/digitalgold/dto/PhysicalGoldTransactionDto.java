package com.capgemini.digitalgold.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PhysicalGoldTransactionDto {
private Integer Id;
private Integer userId;
private Integer branchId;
private Integer deliveryAddressId;

private BigDecimal quantity;
private LocalDateTime createdAt;

}
