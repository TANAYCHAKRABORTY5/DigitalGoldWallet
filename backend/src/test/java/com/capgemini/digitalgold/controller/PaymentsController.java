package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.PaymentsDto;
import com.capgemini.digitalgold.entity.PaymentMethod;
import com.capgemini.digitalgold.entity.PaymentStatus;
import com.capgemini.digitalgold.service.PaymentsServiceImpl;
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

@ExtendWith(MockitoExtension.class)
class PaymentsControllerTest {

    @Mock
    private PaymentsServiceImpl paymentsService;

    @InjectMocks
    private PaymentsController paymentsController;

    @Test
    void testGetPaymentById() {
        PaymentsDto mockPayment = new PaymentsDto();
        mockPayment.setId(1);
        mockPayment.setUserId(100);

        when(paymentsService.getById(1)).thenReturn(mockPayment);

        PaymentsDto response = paymentsController.getPaymentById(1);

        assertEquals(1, response.getId());
        assertEquals(100, response.getUserId());
    }

    @Test
    void testGetAllPayments() {
        PaymentsDto mockPayment = new PaymentsDto();
        mockPayment.setId(1);

        when(paymentsService.getAllPayments()).thenReturn(Arrays.asList(mockPayment));

        ResponseEntity<List<PaymentsDto>> response = paymentsController.getAllPayments();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().get(0).getId());
    }

    @Test
    void testGetByUserId() {
        PaymentsDto mockPayment = new PaymentsDto();
        mockPayment.setUserId(100);

        when(paymentsService.getPaymentsByUserId(100)).thenReturn(Arrays.asList(mockPayment));

        ResponseEntity<List<PaymentsDto>> response = paymentsController.getByUserId(100);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(100, response.getBody().get(0).getUserId());
    }

    @Test
    void testAddPayment() {
        PaymentsDto mockPayment = new PaymentsDto();
        mockPayment.setId(1);
        mockPayment.setPaymentStatus(PaymentStatus.SUCCESS);

        when(paymentsService.addPayment(mockPayment)).thenReturn(mockPayment);

        ResponseEntity<PaymentsDto> response = paymentsController.addPayment(mockPayment);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(PaymentStatus.SUCCESS, response.getBody().getPaymentStatus());
    }

    @Test
    void testGetSuccessfulPayments() {
        PaymentsDto mockPayment = new PaymentsDto();
        mockPayment.setPaymentStatus(PaymentStatus.SUCCESS);

        when(paymentsService.getSuccessfulPayments()).thenReturn(Arrays.asList(mockPayment));

        ResponseEntity<List<PaymentsDto>> response = paymentsController.getSuccessfulPayments();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(PaymentStatus.SUCCESS, response.getBody().get(0).getPaymentStatus());
    }

    @Test
    void testGetUserPayments() {
        PaymentsDto mockPayment = new PaymentsDto();
        mockPayment.setUserId(200);

        when(paymentsService.getPaymentsByUserId(200)).thenReturn(Arrays.asList(mockPayment));

        ResponseEntity<List<PaymentsDto>> response = paymentsController.getUserPayments(200);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(200, response.getBody().get(0).getUserId());
    }

    @Test
    void testGetFailedPayments() {
        PaymentsDto mockPayment = new PaymentsDto();
        mockPayment.setPaymentStatus(PaymentStatus.FAILED);

        when(paymentsService.getFailedPayments()).thenReturn(Arrays.asList(mockPayment));

        ResponseEntity<List<PaymentsDto>> response = paymentsController.getFailedPayments();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(PaymentStatus.FAILED, response.getBody().get(0).getPaymentStatus());
    }

    @Test
    void testGetByPaymentMethod() {
        PaymentsDto mockPayment = new PaymentsDto();
        mockPayment.setId(10);

        when(paymentsService.getByPaymentMethod(PaymentMethod.CREDIT_CARD))
                .thenReturn(Arrays.asList(mockPayment));

        ResponseEntity<List<PaymentsDto>> response =
                paymentsController.getByPaymentMethod("CREDIT_CARD");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(10, response.getBody().get(0).getId());
    }
}