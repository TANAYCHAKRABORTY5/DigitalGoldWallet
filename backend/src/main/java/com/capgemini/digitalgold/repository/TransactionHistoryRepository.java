package com.capgemini.digitalgold.repository;

import com.capgemini.digitalgold.entity.TransactionHistory;
import com.capgemini.digitalgold.entity.TransactionStatus;
import com.capgemini.digitalgold.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionHistoryRepository extends JpaRepository<TransactionHistory, Integer> {
    List<TransactionHistory> findByUserUserId(Integer userId);
    List<TransactionHistory> findByTransactionStatus(TransactionStatus transactionStatus);

    List<TransactionHistory> findByTransactionType(TransactionType transactionType);

    List<TransactionHistory> findByBranch_Id(Integer id);


}