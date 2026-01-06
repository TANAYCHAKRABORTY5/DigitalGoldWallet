package com.capgemini.digitalgold.service;


import com.capgemini.digitalgold.dto.VendorBranchesDto;
import com.capgemini.digitalgold.dto.VendorsDto;

import java.math.BigDecimal;
import java.util.List;

public interface IVendorsService {


    VendorsDto getVendorById(Integer Id);
    List<VendorsDto> getAll();

    VendorsDto updateTotalGoldQuantity(Integer vendorId, BigDecimal quantity);
    VendorsDto addVendor(VendorsDto vendorsDto);

    VendorsDto updateVendor(Integer id, VendorsDto vendorDto);

    //usha
    VendorsDto getByVendorName(String vendorName);
    void updateCurrentGoldPrice(BigDecimal newGoldPrice);

}
