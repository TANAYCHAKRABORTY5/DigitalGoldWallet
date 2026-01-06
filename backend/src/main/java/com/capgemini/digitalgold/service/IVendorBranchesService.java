package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.TransactionHistoryDto;
import com.capgemini.digitalgold.dto.VendorBranchesDto;
import com.capgemini.digitalgold.entity.VendorBranches;

import java.math.BigDecimal;
import java.util.List;

public interface IVendorBranchesService {
    List<VendorBranchesDto> getBranchesByVendorId(Integer vendorId);

    List<VendorBranchesDto> getBranchByCity(String city);

    List<VendorBranchesDto> getAllVendorBranches();


    List<VendorBranchesDto> getBranchesByState(String state);


    //usha

    VendorBranchesDto updateVendorBranch(Integer id, VendorBranchesDto dto);

    VendorBranchesDto getByBranchId(Integer id);

    void transferQuantity(Integer source_Id, Integer destination_Id, BigDecimal quantity);



    //usha
    List<VendorBranchesDto> getByCountry(String country);

    VendorBranchesDto addVendorBranch(VendorBranchesDto dto);
    List<TransactionHistoryDto> getTransactionsByBranchId(Integer id);

}
