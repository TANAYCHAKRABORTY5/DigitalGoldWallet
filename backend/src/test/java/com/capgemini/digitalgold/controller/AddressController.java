package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.AddressDto;
import com.capgemini.digitalgold.service.IAddressService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class   AddressControllerTest {

    @Mock
    private IAddressService addressService;

    @InjectMocks
    private AddressController addressController;

    @Test
    void testGetAddressById() {
        AddressDto mockAddress = new AddressDto();
        mockAddress.setId(1);
        mockAddress.setCity("Hyderabad");

        when(addressService.getAddressById(1)).thenReturn(mockAddress);

        ResponseEntity<AddressDto> response = addressController.getAddressById(1);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Hyderabad", response.getBody().getCity());
    }

    @Test
    void testGetAllUsers() {
        AddressDto addr1 = new AddressDto();
        addr1.setId(1);
        addr1.setCity("Hyderabad");

        AddressDto addr2 = new AddressDto();
        addr2.setId(2);
        addr2.setCity("Pune");

        List<AddressDto> list = Arrays.asList(addr1, addr2);

        when(addressService.getAllUsers()).thenReturn(list);

        ResponseEntity<List<AddressDto>> response = addressController.getAllUsers();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(2, response.getBody().size());
        assertEquals("Hyderabad", response.getBody().get(0).getCity());
        assertEquals("Pune", response.getBody().get(1).getCity());
    }

    @Test
    void testAddAddress() {
        AddressDto mockAddress = new AddressDto();
        mockAddress.setId(1);
        mockAddress.setCity("Delhi");

        when(addressService.addAddress(any(AddressDto.class))).thenReturn(mockAddress);

        ResponseEntity<AddressDto> response = addressController.addAddress(mockAddress);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Delhi", response.getBody().getCity());
    }

    @Test
    void testUpdateAddress() {
        AddressDto mockAddress = new AddressDto();
        mockAddress.setId(1);
        mockAddress.setCity("Mumbai");

        when(addressService.updateAddress(eq(1), any(AddressDto.class))).thenReturn(mockAddress);

        ResponseEntity<AddressDto> response = addressController.updateAddress(1, mockAddress);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Mumbai", response.getBody().getCity());
    }
}