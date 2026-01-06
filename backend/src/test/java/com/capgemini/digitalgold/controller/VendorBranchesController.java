package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.TransactionHistoryDto;
import com.capgemini.digitalgold.dto.VendorBranchesDto;
import com.capgemini.digitalgold.service.VendorBranchesServiceImpl;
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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendorBranchesControllerTest {

    @Mock
    private VendorBranchesServiceImpl vendorBranchesService;

    @InjectMocks
    private VendorBranchesController vendorBranchesController;

    @Test
    void testGetBranchesByVendorId() {
        VendorBranchesDto dto = new VendorBranchesDto(1, 1, 100, BigDecimal.TEN, LocalDateTime.now());

        when(vendorBranchesService.getBranchesByVendorId(1)).thenReturn(List.of(dto));

        ResponseEntity<List<VendorBranchesDto>> response = vendorBranchesController.getBranchesByVendorId(1);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().get(0).getVendorId());
    }

    @Test
    void testGetBranchesByCity() {
        VendorBranchesDto dto = new VendorBranchesDto(2, 2, 200, BigDecimal.ONE, LocalDateTime.now());

        when(vendorBranchesService.getBranchByCity("Mumbai")).thenReturn(List.of(dto));

        ResponseEntity<List<VendorBranchesDto>> response = vendorBranchesController.getBranchesByCity("Mumbai");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(2, response.getBody().get(0).getVendorId());
    }

    @Test
    void testGetAllVendorBranches() {
        VendorBranchesDto dto = new VendorBranchesDto(3, 3, 300, BigDecimal.valueOf(5), LocalDateTime.now());

        when(vendorBranchesService.getAllVendorBranches()).thenReturn(List.of(dto));

        ResponseEntity<List<VendorBranchesDto>> response = vendorBranchesController.getAllVendorBranches();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(3, response.getBody().get(0).getVendorId());
    }

    @Test
    void testGetVendorBranchesByState() {
        VendorBranchesDto dto = new VendorBranchesDto(4, 4, 400, BigDecimal.valueOf(7), LocalDateTime.now());

        when(vendorBranchesService.getBranchesByState("MH")).thenReturn(List.of(dto));

        ResponseEntity<List<VendorBranchesDto>> response = vendorBranchesController.getVendorBranchesByState("MH");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(4, response.getBody().get(0).getVendorId());
    }

    @Test
    void testTransferQuantity() {
        doNothing().when(vendorBranchesService).transferQuantity(1, 2, BigDecimal.valueOf(100));

        ResponseEntity<String> response = vendorBranchesController.transferQuantity(1, 2, BigDecimal.valueOf(100));

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Vendor Branch transfer was successfully", response.getBody());
    }

    @Test
    void testGetByBranchId() {
        VendorBranchesDto dto = new VendorBranchesDto(5, 5, 500, BigDecimal.valueOf(20), LocalDateTime.now());

        when(vendorBranchesService.getByBranchId(5)).thenReturn(dto);

        ResponseEntity<VendorBranchesDto> response = vendorBranchesController.getByBranchId(5);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(5, response.getBody().getVendorId());
    }

    @Test
    void testUpdateVendorBranch() {
        VendorBranchesDto dto = new VendorBranchesDto(6, 6, 600, BigDecimal.valueOf(30), LocalDateTime.now());

        when(vendorBranchesService.updateVendorBranch(6, dto)).thenReturn(dto);

        ResponseEntity<VendorBranchesDto> response = vendorBranchesController.updateVendorBranch(6, dto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(6, response.getBody().getVendorId());
    }

    @Test
    void testGetByCountry() {
        VendorBranchesDto dto = new VendorBranchesDto(7, 7, 700, BigDecimal.valueOf(40), LocalDateTime.now());

        when(vendorBranchesService.getByCountry("India")).thenReturn(List.of(dto));

        ResponseEntity<List<VendorBranchesDto>> response = vendorBranchesController.getByCountry("India");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(7, response.getBody().get(0).getVendorId());
    }

    @Test
    void testAddVendorBranchSuccess() {
        VendorBranchesDto dto = new VendorBranchesDto(8, 8, 800, BigDecimal.valueOf(50), LocalDateTime.now());

        // Stub the service to return the same dto
        when(vendorBranchesService.addVendorBranch(any(VendorBranchesDto.class))).thenReturn(dto);

        ResponseEntity<Map<String, String>> response = vendorBranchesController.addVendorBranch(dto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Vendor Branch added successfully", response.getBody().get("message"));
    }


    @Test
    void testAddVendorBranchValidationFail() {
        VendorBranchesDto dto = new VendorBranchesDto(); // missing vendorId and addressId

        ResponseEntity<Map<String, String>> response = vendorBranchesController.addVendorBranch(dto);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Validation failed", response.getBody().get("message"));
    }

    @Test
    void testGetTransactionsByBranch() {
        TransactionHistoryDto tx = new TransactionHistoryDto();
        tx.setId(99);

        when(vendorBranchesService.getTransactionsByBranchId(1)).thenReturn(Arrays.asList(tx));

        List<TransactionHistoryDto> response = vendorBranchesController.getTransactionsByBranch(1);

        assertEquals(99, response.get(0).getId());
    }
}