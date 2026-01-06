package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.PaymentsDto;

import com.capgemini.digitalgold.dto.TransactionHistoryDto;
import com.capgemini.digitalgold.entity.PaymentMethod;
import com.capgemini.digitalgold.service.IPaymentsService;
import com.capgemini.digitalgold.service.PaymentsServiceImpl;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentsController {


    private final PaymentsServiceImpl paymentsService;

    @GetMapping("/{id}")
    public PaymentsDto getPaymentById(@PathVariable Integer id) {
        return paymentsService.getById(id);

    }

    @GetMapping("/")
    public ResponseEntity<List<PaymentsDto>> getAllPayments(){
        List<PaymentsDto> list = paymentsService.getAllPayments();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/by_user/{userId}")
    public ResponseEntity<List<PaymentsDto>> getByUserId(@PathVariable Integer userId){
        return ResponseEntity.ok(paymentsService.getPaymentsByUserId(userId));
    }

    @PostMapping("/add")
    public ResponseEntity<PaymentsDto> addPayment(@RequestBody PaymentsDto paymentsDto) {
        PaymentsDto savedPayment = paymentsService.addPayment(paymentsDto);
        return ResponseEntity.ok(savedPayment);
    }

    @GetMapping("/successful")
    public ResponseEntity<List<PaymentsDto>> getSuccessfulPayments() {
        List<PaymentsDto> successfulPayments = paymentsService.getSuccessfulPayments();
        return ResponseEntity.ok(successfulPayments);
    }



    @GetMapping("/users/{userId}/payments")
    public ResponseEntity<List<PaymentsDto>> getUserPayments(@PathVariable Integer userId) {
        List<PaymentsDto> payments = paymentsService.getPaymentsByUserId(userId);
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/failed")
    public ResponseEntity<List<PaymentsDto>> getFailedPayments() {
        List<PaymentsDto> result = paymentsService.getFailedPayments();
        return ResponseEntity.ok(result);
    }

    //usha
    @GetMapping("/by_payment_method/{payment_method}")
    public ResponseEntity<List<PaymentsDto>> getByPaymentMethod(@PathVariable("payment_method") String paymentMethod) {
        PaymentMethod method = PaymentMethod.valueOf(paymentMethod.toUpperCase());
        List<PaymentsDto> payments = paymentsService.getByPaymentMethod(method);
        return ResponseEntity.ok(payments);
    }



}

