package com.capgemini.digitalgold.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorBranchesDto {

    private Integer id;
    private Integer vendorId;       // expose vendor_id directly
    private Integer addressId;      // instead of full Address entity
    private BigDecimal quantity;
    private LocalDateTime createdAt;
}