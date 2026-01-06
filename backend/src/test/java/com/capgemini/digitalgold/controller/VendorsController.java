package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.VendorsDto;
import com.capgemini.digitalgold.service.IVendorsService;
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
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;

@ExtendWith(MockitoExtension.class)
class VendorsControllerTest {

    @Mock
    private IVendorsService service;

    @InjectMocks
    private VendorsController controller;

    private VendorsDto buildDto(Integer id, String name, BigDecimal quantity, BigDecimal price) {
        return new VendorsDto(
                id,
                name,
                "John Doe",
                "vendor@example.com",
                "1234567890",
                "http://vendor.com",
                quantity,
                price,
                LocalDateTime.now()
        );
    }

    @Test
    void testGetVendorById() {
        VendorsDto dto = buildDto(1, "VendorA", BigDecimal.valueOf(100), BigDecimal.valueOf(5000));
        when(service.getVendorById(1)).thenReturn(dto);

        VendorsDto response = controller.getVendorById(1);

        assertEquals(1, response.getId());
        assertEquals("VendorA", response.getVendorName());
    }

    @Test
    void testGetAll() {
        VendorsDto dto = buildDto(2, "VendorB", BigDecimal.valueOf(200), BigDecimal.valueOf(6000));
        when(service.getAll()).thenReturn(Arrays.asList(dto));

        List<VendorsDto> response = controller.getAll();

        assertEquals(1, response.size());
        assertEquals("VendorB", response.get(0).getVendorName());
    }

    @Test
    void testUpdateTotalGoldQuantity() {
        VendorsDto dto = buildDto(3, "VendorC", BigDecimal.valueOf(300), BigDecimal.valueOf(7000));
        when(service.updateTotalGoldQuantity(3, BigDecimal.valueOf(300))).thenReturn(dto);

        ResponseEntity<VendorsDto> response = controller.updateTotalGoldQuantity(3, BigDecimal.valueOf(300));

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(BigDecimal.valueOf(300), response.getBody().getTotalGoldQuantity());
    }

    @Test
    void testAddVendor() {
        VendorsDto dto = buildDto(4, "VendorD", BigDecimal.valueOf(400), BigDecimal.valueOf(8000));
        when(service.addVendor(dto)).thenReturn(dto);

        ResponseEntity<VendorsDto> response = controller.add(dto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("VendorD", response.getBody().getVendorName());
    }

    @Test
    void testUpdateVendor() {
        VendorsDto dto = buildDto(5, "VendorE", BigDecimal.valueOf(500), BigDecimal.valueOf(9000));
        when(service.updateVendor(5, dto)).thenReturn(dto);

        ResponseEntity<VendorsDto> response = controller.updateVendor(5, dto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("VendorE", response.getBody().getVendorName());
    }

    @Test
    void testGetByVendorName() {
        VendorsDto dto = buildDto(6, "VendorF", BigDecimal.valueOf(600), BigDecimal.valueOf(10000));
        when(service.getByVendorName("VendorF")).thenReturn(dto);

        ResponseEntity<VendorsDto> response = controller.getByVendorName("VendorF");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("VendorF", response.getBody().getVendorName());
    }

    @Test
    void testUpdateCurrentGoldPrice() {
        doNothing().when(service).updateCurrentGoldPrice(BigDecimal.valueOf(11000));

        ResponseEntity<Map<String, String>> response = controller.updateCurrentGoldPrice(BigDecimal.valueOf(11000));

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("All Vendor Current gold Price updated successfully", response.getBody().get("message"));
        assertEquals(LocalDateTime.now().toLocalDate().toString(), response.getBody().get("timeStamp"));
    }
}