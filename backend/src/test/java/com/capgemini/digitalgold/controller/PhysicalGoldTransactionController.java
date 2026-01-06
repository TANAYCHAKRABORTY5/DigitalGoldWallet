package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.PhysicalGoldTransactionDto;
import com.capgemini.digitalgold.service.PhysicalGoldTransactionsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhysicalGoldTransactionsControllerTest {

    @Mock
    private PhysicalGoldTransactionsServiceImpl service;

    @InjectMocks
    private PhysicalGoldTransactionsController controller;

    private PhysicalGoldTransactionDto buildDto(Integer id, Integer userId, Integer branchId) {
        PhysicalGoldTransactionDto dto = new PhysicalGoldTransactionDto();
        dto.setId(id);
        dto.setUserId(userId);
        dto.setBranchId(branchId);
        dto.setDeliveryAddressId(999);
        dto.setQuantity(BigDecimal.valueOf(10.5));
        dto.setCreatedAt(LocalDateTime.now());
        return dto;
    }

    @Test
    void testGetById() {
        PhysicalGoldTransactionDto mockDto = buildDto(1, 100, 10);
        when(service.getById(1)).thenReturn(mockDto);

        PhysicalGoldTransactionDto response = controller.getById(1);

        assertEquals(1, response.getId());
        assertEquals(100, response.getUserId());
    }

    @Test
    void testAddPgt() {
        PhysicalGoldTransactionDto mockDto = buildDto(2, 200, 20);
        when(service.addPgt(mockDto)).thenReturn(mockDto);

        ResponseEntity<PhysicalGoldTransactionDto> response = controller.addPgt(mockDto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(2, response.getBody().getId());
    }

    @Test
    void testUpdatePhysicalGoldTransaction() {
        PhysicalGoldTransactionDto mockDto = buildDto(3, 300, 30);
        when(service.updatePhysicalGoldTransaction(3, mockDto)).thenReturn(mockDto);

        ResponseEntity<PhysicalGoldTransactionDto> response =
                controller.updatePhysicalGoldTransaction(3, mockDto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(3, response.getBody().getId());
    }

    @Test
    void testGetTransactionsByBranchId() {
        PhysicalGoldTransactionDto mockDto = buildDto(4, 400, 40);
        when(service.getTransactionsByBranchId(40)).thenReturn(Arrays.asList(mockDto));

        ResponseEntity<List<PhysicalGoldTransactionDto>> response =
                controller.getTransactionsByBranchId(40);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(40, response.getBody().get(0).getBranchId());
    }

    @Test
    void testGetPhysicalGoldTransactionsByUserId() {
        PhysicalGoldTransactionDto mockDto = buildDto(5, 500, 50);
        when(service.getPhysicalGoldTransactionsByUserId(500)).thenReturn(Arrays.asList(mockDto));

        ResponseEntity<List<PhysicalGoldTransactionDto>> response =
                controller.getPhysicalGoldTransactionsByUserId(500);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(500, response.getBody().get(0).getUserId());
    }

    @Test
    void testGetAllByDeliveryCity() {
        PhysicalGoldTransactionDto mockDto = buildDto(6, 600, 60);
        // Suppose service filters by city, we just return mockDto
        when(service.getAllByDeliveryCity("Hyderabad")).thenReturn(Arrays.asList(mockDto));

        ResponseEntity<List<PhysicalGoldTransactionDto>> response =
                controller.getAllByDeliveryCity("Hyderabad");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(6, response.getBody().get(0).getId());
    }

    @Test
    void testGetAllPayments() {
        PhysicalGoldTransactionDto mockDto = buildDto(7, 700, 70);
        when(service.getAll()).thenReturn(Arrays.asList(mockDto));

        ResponseEntity<List<PhysicalGoldTransactionDto>> response = controller.getAllPayments();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(7, response.getBody().get(0).getId());
    }

    @Test
    void testGetByDeliveryState() {
        PhysicalGoldTransactionDto mockDto = buildDto(8, 800, 80);
        when(service.getByDeliveryState("Telangana")).thenReturn(Arrays.asList(mockDto));

        ResponseEntity<List<PhysicalGoldTransactionDto>> response =
                controller.getByDeliveryState("Telangana");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(8, response.getBody().get(0).getId());
    }
}