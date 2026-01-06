package com.capgemini.digitalgold.repository;

import com.capgemini.digitalgold.entity.PaymentMethod;
import com.capgemini.digitalgold.entity.PaymentStatus;
import com.capgemini.digitalgold.entity.Payments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface PaymentsRepository extends JpaRepository<Payments, Integer> {
    List<Payments> findByPaymentStatus(PaymentStatus status);
    List<Payments> findByUserUserId(Integer userId);


    List<Payments> findByPaymentMethod(PaymentMethod paymentMethod);
}