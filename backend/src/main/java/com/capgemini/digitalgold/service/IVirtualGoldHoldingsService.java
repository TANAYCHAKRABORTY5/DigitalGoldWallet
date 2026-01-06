package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.VirtualGoldHoldingsDto;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;
import java.util.List;

public interface IVirtualGoldHoldingsService {
    List<VirtualGoldHoldingsDto> getByUserAndVendor(Integer userId,Integer VendorId);

    VirtualGoldHoldingsDto addNewVirtualHolding(VirtualGoldHoldingsDto virtualGoldHoldingsDto);

    VirtualGoldHoldingsDto updateVirtualHolding(Integer id,VirtualGoldHoldingsDto virtualGoldHoldingsDto);

    VirtualGoldHoldingsDto getHoldingByHolding_id(Integer id);

    List<VirtualGoldHoldingsDto> getHoldingsByUserId(Integer userId);


    List<VirtualGoldHoldingsDto> getAllVirtualGoldHoldings();
    BigDecimal getTotalVirtualGoldHolding(Long userId);

}
