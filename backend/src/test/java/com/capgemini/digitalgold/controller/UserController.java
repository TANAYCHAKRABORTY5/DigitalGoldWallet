package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.*;
import com.capgemini.digitalgold.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock private UserServiceImp userServiceImp;
    @Mock private ITransactionHistoryService transactionHistoryService;
    @Mock private IVirtualGoldHoldingsService virtualGoldHoldingsService;
    @Mock private PaymentsServiceImpl paymentsService;
    @Mock private IPhysicalGoldTransactionsService physicalGoldTransactionsService;

    @InjectMocks
    private UserController userController;

    @Test
    void testGetById() {
        UsersDto mockUser = new UsersDto();
        mockUser.setUserId(1);
        mockUser.setName("John");

        when(userServiceImp.getUsersById(1)).thenReturn(mockUser);

        ResponseEntity<UsersDto> response = userController.getById(1);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("John", response.getBody().getName());
    }

    @Test
    void testAddUser() {
        UsersDto mockUser = new UsersDto();
        mockUser.setUserId(2);
        mockUser.setName("Alice");

        when(userServiceImp.addUser(mockUser)).thenReturn(mockUser);

        ResponseEntity<UsersDto> response = userController.add(mockUser);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Alice", response.getBody().getName());
    }

    @Test
    void testUpdateUser() {
        UsersDto mockUser = new UsersDto();
        mockUser.setUserId(1);
        mockUser.setName("Updated");

        when(userServiceImp.updateUser(1, mockUser)).thenReturn(mockUser);

        ResponseEntity<UsersDto> response = userController.update(1, mockUser);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Updated", response.getBody().getName());
    }

    @Test
    void testGetAllUsers() {
        UsersDto mockUser = new UsersDto();
        mockUser.setUserId(1);
        mockUser.setName("AdminUser");

        when(userServiceImp.getAllUsers()).thenReturn(List.of(mockUser));

        ResponseEntity<List<UsersDto>> response = userController.getAllUsers();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("AdminUser", response.getBody().get(0).getName());
    }

    @Test
    void testGetUsersByCity() {
        UsersDto mockUser = new UsersDto();
        mockUser.setUserId(1);
        mockUser.setName("CityUser");

        when(userServiceImp.getUsersByCity("Mumbai")).thenReturn(List.of(mockUser));

        ResponseEntity<List<UsersDto>> response = userController.getUsersByCity("Mumbai");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("CityUser", response.getBody().get(0).getName());
    }

    @Test
    void testGetUsersByName() {
        UsersDto mockUser = new UsersDto();
        mockUser.setUserId(1);
        mockUser.setName("John");

        when(userServiceImp.getUsersByName("John")).thenReturn(List.of(mockUser));

        ResponseEntity<List<UsersDto>> response = userController.getUsersByName("John");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("John", response.getBody().get(0).getName());
    }

    @Test
    void testUpdateBalance() {
        UsersDto mockUser = new UsersDto();
        mockUser.setUserId(1);
        mockUser.setBalance(BigDecimal.valueOf(500));

        when(userServiceImp.updateUserBalance(1, BigDecimal.valueOf(500))).thenReturn(mockUser);

        ResponseEntity<UsersDto> response = userController.updateBalance(1, BigDecimal.valueOf(500));

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(BigDecimal.valueOf(500), response.getBody().getBalance());
    }

    @Test
    void testUpdateAddress() {
        AddressDto addressDto = new AddressDto();
        addressDto.setId(1);
        addressDto.setCity("Mumbai");

        when(userServiceImp.updateUserAddress(1, 1, addressDto)).thenReturn(addressDto);

        ResponseEntity<AddressDto> response = userController.updateAddress(1, 1, addressDto);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Mumbai", response.getBody().getCity());
    }

    @Test
    void testGetTotalVirtualGoldHoldingValid() {
        when(virtualGoldHoldingsService.getTotalVirtualGoldHolding(1L)).thenReturn(BigDecimal.valueOf(50));

        ResponseEntity<?> response = userController.getTotalVirtualGoldHolding(1);

        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(BigDecimal.valueOf(50), body.get("totalVirtualGold"));
    }

    @Test
    void testGetTotalVirtualGoldHoldingInvalid() {
        ResponseEntity<?> response = userController.getTotalVirtualGoldHolding(0);

        assertEquals(400, response.getStatusCodeValue());
        Map<String, String> body = (Map<String, String>) response.getBody();
        assertEquals("Validation failed", body.get("message"));
    }

    @Test
    void testGetUserPaymentsValid() {
        PaymentsDto payment = new PaymentsDto();
        payment.setId(10);

        when(paymentsService.getPaymentsByUserId(1)).thenReturn(List.of(payment));

        ResponseEntity<?> response = userController.getUserPayments(1);

        assertEquals(200, response.getStatusCodeValue());
        List<PaymentsDto> body = (List<PaymentsDto>) response.getBody();
        assertEquals(10, body.get(0).getId());
    }

    @Test
    void testGetUserPaymentsInvalid() {
        ResponseEntity<?> response = userController.getUserPayments(0);

        assertEquals(400, response.getStatusCodeValue());
        Map<String, String> body = (Map<String, String>) response.getBody();
        assertEquals("Validation failed", body.get("message"));
    }

    @Test
    void testGetBalanceByUserId() {
        when(userServiceImp.getBalanceByUserId(1)).thenReturn(BigDecimal.valueOf(1000));

        ResponseEntity<BigDecimal> response = userController.getBalanceByUserId(1);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(BigDecimal.valueOf(1000), response.getBody());
    }

    @Test
    void testGetTotalPhysicalGoldHoldingValid() {
        when(physicalGoldTransactionsService.getTotalPhysicalGoldHolding(1)).thenReturn(BigDecimal.valueOf(20));

        ResponseEntity<?> response = userController.getTotalPhysicalGoldHolding(1);

        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(BigDecimal.valueOf(20), body.get("totalPhysicalGold"));
    }

    @Test
    void testGetTotalPhysicalGoldHoldingInvalid() {
        ResponseEntity<?> response = userController.getTotalPhysicalGoldHolding(0);

        assertEquals(400, response.getStatusCodeValue());
        Map<String, String> body = (Map<String, String>) response.getBody();
        assertEquals("Validation failed", body.get("message"));
    }

    @Test
    void testGetUsersByState() {
        UsersDto mockUser = new UsersDto();
        mockUser.setUserId(1);
        mockUser.setName("StateUser");

        when(userServiceImp.getUsersByState("Maharashtra")).thenReturn(List.of(mockUser));

        ResponseEntity<List<UsersDto>> response = userController.getUsersByState("Maharashtra");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("StateUser", response.getBody().get(0).getName());
    }
}