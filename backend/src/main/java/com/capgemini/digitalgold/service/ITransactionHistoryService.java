package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.TransactionHistoryDto;
import com.capgemini.digitalgold.entity.TransactionHistory;

import java.util.List;

public interface ITransactionHistoryService {
    List<TransactionHistoryDto> getByUserId(Integer userId);
    List<TransactionHistoryDto> getAll();
    List<TransactionHistoryDto> getSuccessfulTransactions();
    List<TransactionHistoryDto> getFailedTransactions();
    TransactionHistoryDto getByTransactionId(Integer id);
    TransactionHistoryDto addTransactionHistory(TransactionHistoryDto transactionHistoryDto);
    List<TransactionHistoryDto> getByTransactionType(String transactionType);
}
