package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.PaymentsDto;
import com.capgemini.digitalgold.entity.PaymentMethod;
import com.capgemini.digitalgold.entity.Payments;

import java.util.List;

public interface IPaymentsService {
     PaymentsDto getById(Integer id);

     List<PaymentsDto> getAllPayments();

    List<PaymentsDto> getPaymentsByUserId(Integer userId);

    PaymentsDto addPayment(PaymentsDto paymentsDto);

    List<PaymentsDto> getSuccessfulPayments();

    List<PaymentsDto> getFailedPayments();

    //usha

    List<PaymentsDto> getByPaymentMethod(PaymentMethod paymentMethod);

}
