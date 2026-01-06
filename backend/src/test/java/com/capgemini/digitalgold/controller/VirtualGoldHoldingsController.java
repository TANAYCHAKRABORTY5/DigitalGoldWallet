package com.capgemini.digitalgold.controller;
import com.capgemini.digitalgold.dto.VirtualGoldHoldingsDto;
import com.capgemini.digitalgold.service.VirtualGoldHoldingsServiceImpl;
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

class VirtualGoldHoldingsControllerTest {
    @Mock
    private VirtualGoldHoldingsServiceImpl service;

    @InjectMocks
    private VirtualGoldHoldingsController controller;
    private VirtualGoldHoldingsDto buildDto(Integer id, Integer userId, Integer branchId, BigDecimal quantity) {
        return new VirtualGoldHoldingsDto(
                id,
                userId,
                branchId,
                quantity,
                LocalDateTime.now()
        );
    }

    @Test
    void testGetByUserAndVendor() {
        VirtualGoldHoldingsDto dto = buildDto(1, 100, 200, BigDecimal.valueOf(10));
        when(service.getByUserAndVendor(100, 200)).thenReturn(Arrays.asList(dto));
        ResponseEntity<List<VirtualGoldHoldingsDto>> response = controller.getByUserandVendor(100, 200);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(100, response.getBody().get(0).getUserId());
        assertEquals(200, response.getBody().get(0).getBranchId());
    }

    @Test
    void testAddHolding() {
        VirtualGoldHoldingsDto dto = buildDto(2, 101, 201, BigDecimal.valueOf(20));
        when(service.addNewVirtualHolding(dto)).thenReturn(dto);
        ResponseEntity<VirtualGoldHoldingsDto> response = controller.addHolding(dto);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(2, response.getBody().getId());
    }

    @Test
    void testUpdateHolding() {
        VirtualGoldHoldingsDto dto = buildDto(3, 102, 202, BigDecimal.valueOf(30));
        when(service.updateVirtualHolding(3, dto)).thenReturn(dto);
        ResponseEntity<VirtualGoldHoldingsDto> response = controller.updateHolding(3, dto);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(3, response.getBody().getId());
    }

    @Test
    void testGetHoldingById() {
        VirtualGoldHoldingsDto dto = buildDto(4, 103, 203, BigDecimal.valueOf(40));
        when(service.getHoldingByHolding_id(4)).thenReturn(dto);
        ResponseEntity<VirtualGoldHoldingsDto> response = controller.getHoldingById(4);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(4, response.getBody().getId());
    }

    @Test
    void testGetHoldingByUserId() {
        VirtualGoldHoldingsDto dto = buildDto(5, 104, 204, BigDecimal.valueOf(50));
        when(service.getHoldingsByUserId(104)).thenReturn(Arrays.asList(dto));
        ResponseEntity<List<VirtualGoldHoldingsDto>> response = controller.getHoldingByUserId(104);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(104, response.getBody().get(0).getUserId());
    }

    @Test
    void testGetAllVirtualGoldHolding() {
        VirtualGoldHoldingsDto dto = buildDto(6, 105, 205, BigDecimal.valueOf(60));
        when(service.getAllVirtualGoldHoldings()).thenReturn(Arrays.asList(dto));
        ResponseEntity<List<VirtualGoldHoldingsDto>> response = controller.getAllVirtualGoldHolding();
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(6, response.getBody().get(0).getId());
    }

    @Test
    void testGetTotalVirtualGoldHolding_validUserId() {
        when(service.getTotalVirtualGoldHolding(106L)).thenReturn(BigDecimal.valueOf(100));
        ResponseEntity<BigDecimal> response = controller.getTotalVirtualGoldHolding(106);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(BigDecimal.valueOf(100), response.getBody());
    }

    @Test
    void testGetTotalVirtualGoldHolding_invalidUserId() {
        ResponseEntity<BigDecimal> response = controller.getTotalVirtualGoldHolding(0);
        assertEquals(400, response.getStatusCodeValue());
        assertEquals(BigDecimal.ZERO, response.getBody());
    }
}
