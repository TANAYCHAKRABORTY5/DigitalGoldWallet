package com.capgemini.digitalgold.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VirtualGoldHoldingsDto {
    private Integer id;
    private Integer userId;
    private Integer branchId;
    private BigDecimal quantity;
    private LocalDateTime createdAt;

}
