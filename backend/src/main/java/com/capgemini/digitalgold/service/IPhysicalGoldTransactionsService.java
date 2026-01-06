package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.PhysicalGoldTransactionDto;
import com.capgemini.digitalgold.entity.PhysicalGoldTransaction;

import java.util.List;
import java.math.BigDecimal;

public interface IPhysicalGoldTransactionsService {
    PhysicalGoldTransactionDto getById(Integer transactionId);
    PhysicalGoldTransactionDto addPgt(PhysicalGoldTransactionDto pgt);
    PhysicalGoldTransactionDto updatePhysicalGoldTransaction(Integer transactionId, PhysicalGoldTransactionDto transaction);

    List<PhysicalGoldTransactionDto> getTransactionsByBranchId(Integer branchId);
    List<PhysicalGoldTransactionDto> getPhysicalGoldTransactionsByUserId(Integer userId);

    List<PhysicalGoldTransactionDto> getAllByDeliveryCity(String city);

    // Returns the total physical gold quantity held by a user (sum of quantities of their physical transactions)
    BigDecimal getTotalPhysicalGoldHolding(Integer userId);


    //usha

    List<PhysicalGoldTransactionDto> getAll();

    List<PhysicalGoldTransactionDto> getByDeliveryState(String state);
}
