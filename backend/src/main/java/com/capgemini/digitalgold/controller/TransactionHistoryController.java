package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.TransactionHistoryDto;
import com.capgemini.digitalgold.service.TransactionHistoryServiceImpl;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1")
@RequiredArgsConstructor
public class TransactionHistoryController {

    private final TransactionHistoryServiceImpl transactionHistoryService;

    @GetMapping("/transaction_history")
    public List<TransactionHistoryDto> getAll(){
        return transactionHistoryService.getAll();
    }

    @GetMapping("/successful")
    public ResponseEntity<List<TransactionHistoryDto>> getSuccessfulTransactions() {
        List<TransactionHistoryDto> transactions = transactionHistoryService.getSuccessfulTransactions();

        if (transactions.isEmpty()) {
            return ResponseEntity.badRequest().body(null);
        }

        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/failed")
    public ResponseEntity<List<TransactionHistoryDto>> getFailedTransactions() {
        return ResponseEntity.ok(transactionHistoryService.getFailedTransactions());
    }
    @GetMapping("/transaction/{transaction_id}")
    public ResponseEntity<TransactionHistoryDto> getTransactionById(Integer transactionId) {

        TransactionHistoryDto dto = transactionHistoryService.getByTransactionId(transactionId);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/transaction_history/add")
    public ResponseEntity<TransactionHistoryDto> addTransactionHistory(@Valid @RequestBody TransactionHistoryDto dto) {
        TransactionHistoryDto savedDto = transactionHistoryService.addTransactionHistory(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedDto);
    }

    @GetMapping("/transaction_history/by_type/{transaction_type}")
    public ResponseEntity<List<TransactionHistoryDto>> getByTransactionType(
            @PathVariable("transaction_type") String transactionType) {

        List<TransactionHistoryDto> result = transactionHistoryService.getByTransactionType(transactionType);
        return ResponseEntity.ok(result);
    }


}
