package com.capgemini.digitalgold.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.antlr.v4.runtime.misc.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorsDto {
    private Integer id;
    private String vendorName;
    private String contactPersonName;
    private String email;
    private String contactPhone;
    private String websiteURL;
    private BigDecimal totalGoldQuantity;
    private BigDecimal currentGoldPrice;
    private LocalDateTime createdAt;
}
