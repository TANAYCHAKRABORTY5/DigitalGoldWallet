package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.PhysicalGoldTransactionDto;
import com.capgemini.digitalgold.entity.PhysicalGoldTransaction;
import com.capgemini.digitalgold.exception.ResourceNotFoundException;
import com.capgemini.digitalgold.repository.PhysicalGoldTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.Cache;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "physicalGoldTransactions")
@EnableCaching
public class PhysicalGoldTransactionsServiceImpl implements IPhysicalGoldTransactionsService{

    private final PhysicalGoldTransactionRepository physicalGoldTransactionRepository;
    private final ModelMapper mapper;

    @Override
    @Cacheable(key="#transactionId")
    public PhysicalGoldTransactionDto getById(Integer transactionId) {
        PhysicalGoldTransaction pgt=physicalGoldTransactionRepository.findById(transactionId).orElseThrow(()->new ResourceNotFoundException("Not fount"));
        return mapper.map(pgt, PhysicalGoldTransactionDto.class);
    }

    @Override
    @Cacheable
    public PhysicalGoldTransactionDto addPgt(PhysicalGoldTransactionDto pgt) {
        PhysicalGoldTransaction pgtEntity=mapper.map(pgt, PhysicalGoldTransaction.class);
        PhysicalGoldTransaction savedPgt=physicalGoldTransactionRepository.save(pgtEntity);
        return mapper.map(savedPgt, PhysicalGoldTransactionDto.class);
    }

    @Override
    @CachePut(key = "#transactionId")
    public PhysicalGoldTransactionDto updatePhysicalGoldTransaction(Integer transactionId, PhysicalGoldTransactionDto transaction) {
        // Step 1: Find existing entity or throw if not found
        PhysicalGoldTransaction existingEntity = physicalGoldTransactionRepository.findById(transactionId).orElseThrow(() -> new ResourceNotFoundException("Transaction with id " + transactionId + " not found"));

        // Step 2: Map incoming DTO fields onto the existing entity
        mapper.map(transaction, existingEntity);

        // Step 3: Save updated entity
        PhysicalGoldTransaction savedEntity = physicalGoldTransactionRepository.save(existingEntity);

        // Step 4: Convert back to DTO and return
        return mapper.map(savedEntity, PhysicalGoldTransactionDto.class);
    }

    @Override
    @Cacheable(key = "#branchId")
    public List<PhysicalGoldTransactionDto> getTransactionsByBranchId(Integer branchId) {
        if(branchId == null || branchId <0){
            throw new IllegalArgumentException("Invalid Branch Id");
        }
        List<PhysicalGoldTransaction> transactions = physicalGoldTransactionRepository.findByBranch_Id(branchId);
        if (transactions.isEmpty()) {
            throw new ResourceNotFoundException("No Physical Gold Transactions found for branch_id: " + branchId);
        }

        return transactions.stream()
                .map(transaction -> mapper.map(transaction,PhysicalGoldTransactionDto.class))
                .collect(Collectors.toList());
    }


    @Override
    @Cacheable(key = "#userId")
    public List<PhysicalGoldTransactionDto> getPhysicalGoldTransactionsByUserId(Integer userId) {
        List<PhysicalGoldTransaction> transactions =
                physicalGoldTransactionRepository.findByUserUserId(userId);

        if (transactions.isEmpty()) {
            throw new RuntimeException("Validation failed: No physical gold transactions found for user " + userId);
        }

        return transactions.stream()
                .map(tx -> mapper.map(tx, PhysicalGoldTransactionDto.class))
                .collect(Collectors.toList());
    }




    @Override
    @Cacheable(key = "#city.trim().toLowerCase()")
    public List<PhysicalGoldTransactionDto> getAllByDeliveryCity(String city) {
        List<PhysicalGoldTransaction> transactions =
                physicalGoldTransactionRepository.findAllByDeliverAddress_CityIgnoreCase(city.trim());

        return transactions.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private PhysicalGoldTransactionDto toDto(PhysicalGoldTransaction txn) {
        return mapper.map(txn, PhysicalGoldTransactionDto.class);
    }

    @Override
    @Cacheable(key = "#userId")
    public BigDecimal getTotalPhysicalGoldHolding(Integer userId) {
        if (userId == null || userId <= 0) {
            return BigDecimal.ZERO;
        }

        List<PhysicalGoldTransaction> transactions = physicalGoldTransactionRepository.findByUserUserId(userId);
        if (transactions == null || transactions.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return transactions.stream()
                .map(PhysicalGoldTransaction::getQuantity)
                .filter(q -> q != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    //usha

    @Override
    @Cacheable
    public List<PhysicalGoldTransactionDto> getAll() {
        return physicalGoldTransactionRepository.findAll().stream().map(physicalGoldTransaction -> mapper.map(physicalGoldTransaction, PhysicalGoldTransactionDto.class)).collect(Collectors.toList());
    }


    @Override
    @Cacheable(key = "#state.trim().toLowerCase()")
    public List<PhysicalGoldTransactionDto> getByDeliveryState(String state) {
        return physicalGoldTransactionRepository.findByDeliverAddress_State(state)
                .stream()
                .map(tx -> mapper.map(tx, PhysicalGoldTransactionDto.class))
                .collect(Collectors.toList());

    }

}
