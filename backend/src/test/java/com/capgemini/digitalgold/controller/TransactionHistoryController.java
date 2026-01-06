package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.TransactionHistoryDto;
import com.capgemini.digitalgold.service.TransactionHistoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionHistoryControllerTest {

    @Mock
    private TransactionHistoryServiceImpl service;

    @InjectMocks
    private TransactionHistoryController controller;

    private TransactionHistoryDto buildDto(Integer id, String type, String status) {
        return new TransactionHistoryDto(
                id,
                100 + id, // userId
                200 + id, // branchId
                type,
                status,
                BigDecimal.valueOf(10.5),
                BigDecimal.valueOf(500.0),
                LocalDateTime.now()
        );
    }

    @Test
    void testGetAll() {
        TransactionHistoryDto dto = buildDto(1, "BUY", "SUCCESS");
        when(service.getAll()).thenReturn(Arrays.asList(dto));

        List<TransactionHistoryDto> response = controller.getAll();

        assertEquals(1, response.size());
        assertEquals("BUY", response.get(0).getTransactionType());
    }

    @Test
    void testGetSuccessfulTransactions_nonEmpty() {
        TransactionHistoryDto dto = buildDto(2, "SELL", "SUCCESS");
        when(service.getSuccessfulTransactions()).thenReturn(Arrays.asList(dto));

        ResponseEntity<List<TransactionHistoryDto>> response = controller.getSuccessfulTransactions();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("SUCCESS", response.getBody().get(0).getTransactionStatus());
    }

    @Test
    void testGetSuccessfulTransactions_empty() {
        when(service.getSuccessfulTransactions()).thenReturn(Collections.emptyList());

        ResponseEntity<List<TransactionHistoryDto>> response = controller.getSuccessfulTransactions();

        assertEquals(400, response.getStatusCodeValue());
        assertEquals(null, response.getBody());
    }

    @Test
    void testGetFailedTransactions() {
        TransactionHistoryDto dto = buildDto(3, "BUY", "FAILED");
        when(service.getFailedTransactions()).thenReturn(Arrays.asList(dto));

        ResponseEntity<List<TransactionHistoryDto>> response = controller.getFailedTransactions();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("FAILED", response.getBody().get(0).getTransactionStatus());
    }

    @Test
    void testGetTransactionById() {
        TransactionHistoryDto dto = buildDto(4, "SELL", "SUCCESS");
        when(service.getByTransactionId(4)).thenReturn(dto);

        ResponseEntity<TransactionHistoryDto> response = controller.getTransactionById(4);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(4, response.getBody().getId());
        assertEquals("SELL", response.getBody().getTransactionType());
    }

    @Test
    void testAddTransactionHistory() {
        TransactionHistoryDto dto = buildDto(5, "BUY", "SUCCESS");
        when(service.addTransactionHistory(dto)).thenReturn(dto);

        ResponseEntity<TransactionHistoryDto> response = controller.addTransactionHistory(dto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(5, response.getBody().getId());
        assertEquals("SUCCESS", response.getBody().getTransactionStatus());
    }

    @Test
    void testGetByTransactionType() {
        TransactionHistoryDto dto = buildDto(6, "BUY", "SUCCESS");
        when(service.getByTransactionType("BUY")).thenReturn(Arrays.asList(dto));

        ResponseEntity<List<TransactionHistoryDto>> response = controller.getByTransactionType("BUY");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("BUY", response.getBody().get(0).getTransactionType());
    }
}