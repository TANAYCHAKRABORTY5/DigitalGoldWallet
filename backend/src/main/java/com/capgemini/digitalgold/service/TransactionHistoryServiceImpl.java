package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.TransactionHistoryDto;
import com.capgemini.digitalgold.entity.TransactionHistory;
import com.capgemini.digitalgold.entity.TransactionStatus;
import com.capgemini.digitalgold.entity.TransactionType;
import com.capgemini.digitalgold.exception.ResourceNotFoundException;
import com.capgemini.digitalgold.repository.TransactionHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "transactionHistory")
@EnableCaching

public class TransactionHistoryServiceImpl implements ITransactionHistoryService{

    private final TransactionHistoryRepository transactionHistoryRepository;
    private final ModelMapper mapper;

    @Cacheable(key = "'user_'+#userId")
    public List<TransactionHistoryDto> getByUserId(Integer userId){
        return transactionHistoryRepository.findByUserUserId(userId).stream()
                .map(history -> mapper.map(history,TransactionHistoryDto.class)).collect(Collectors.toList());
    }

    @Override
    @CacheEvict(allEntries = true)
    public List<TransactionHistoryDto> getAll() {
        List<TransactionHistory> history=transactionHistoryRepository.findAll();
        return history.stream().map(th->mapper.map(th, TransactionHistoryDto.class)).collect(Collectors.toList());
    }

    @Override
    @Cacheable(key = "'success'")

    public List<TransactionHistoryDto> getSuccessfulTransactions() {
        List<TransactionHistory> history = transactionHistoryRepository.findByTransactionStatus(TransactionStatus.SUCCESS);
        return history.stream().map(th -> mapper.map(th, TransactionHistoryDto.class)).collect(Collectors.toList());
    }

    @Override
    @Cacheable(key = "'failed'")
    public List<TransactionHistoryDto> getFailedTransactions() {
        return transactionHistoryRepository.findByTransactionStatus(TransactionStatus.FAILED)
                .stream()
                .map(transaction -> mapper.map(transaction, TransactionHistoryDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(key = "#id")
    public TransactionHistoryDto getByTransactionId(Integer id) {
        TransactionHistory entity = transactionHistoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction history not found with id: " + id));

        return mapper.map(entity, TransactionHistoryDto.class);
    }


    @Override
    @CachePut(key = "#result.id")
    public TransactionHistoryDto addTransactionHistory(TransactionHistoryDto transactionHistoryDto) {
        // Validate mandatory fields (optional but recommended)
//        if (transactionHistoryDto.getUserId() == null || transactionHistoryDto.getBranchId() == null) {
//            throw new IllegalArgumentException("User ID and Branch ID are required");
//        }
        // Validate mandatory fields (require userId; branchId is optional)
        if (transactionHistoryDto.getUserId() == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        // Map DTO to Entity
        TransactionHistory entity = mapper.map(transactionHistoryDto, TransactionHistory.class);

        // Ensure createdAt is set
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(java.time.LocalDateTime.now());
        }

        // Save entity
        TransactionHistory savedEntity = transactionHistoryRepository.save(entity);

        // Map back to DTO
        return mapper.map(savedEntity, TransactionHistoryDto.class);
    }



    @Override
    @Cacheable(key = "'type_'+#transactionType")
    public List<TransactionHistoryDto> getByTransactionType(String transactionType) {
        if (!StringUtils.hasText(transactionType)) {
            throw new ResourceNotFoundException("Transaction type is required");
        }

        // Normalize: spaces → underscores, trim, uppercase
        String normalized = transactionType.trim()
                .replace(' ', '_')
                .toUpperCase(Locale.ROOT);

        final TransactionType type;
        try {
            type = TransactionType.valueOf(normalized);
        } catch (IllegalArgumentException ex) {

            throw new ResourceNotFoundException("Invalid transaction type: " + transactionType);
        }

        List<TransactionHistory> historyList = transactionHistoryRepository.findByTransactionType(type);

        return historyList.stream()
                .map(h -> mapper.map(h, TransactionHistoryDto.class))
                .collect(Collectors.toList());
    }

        }
