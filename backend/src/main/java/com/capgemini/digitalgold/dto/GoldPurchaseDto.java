package com.capgemini.digitalgold.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoldPurchaseDto{

    private Integer id;
    private BigDecimal quantity;
    private LocalDateTime createdAt;

    @JsonIgnore
    private Integer userId;
    private Integer paymentId;


}