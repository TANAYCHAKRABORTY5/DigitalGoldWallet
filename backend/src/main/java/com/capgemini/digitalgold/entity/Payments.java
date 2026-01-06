package com.capgemini.digitalgold.entity;

import com.capgemini.digitalgold.converters.PaymentMethodConverter;
import com.capgemini.digitalgold.converters.PaymentStatusConverter;
import com.capgemini.digitalgold.converters.PaymentTransactionTypeConverter;
import com.capgemini.digitalgold.converters.TransactionTypeConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "payments")
public class Payments {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Integer id;

    @ManyToOne
    @JoinColumn(name= "user_id")
    private Users user;

    private BigDecimal amount;


//    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method")
    @Convert(converter = PaymentMethodConverter.class)
    private PaymentMethod paymentMethod;


    //    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type")
    @Convert(converter = PaymentTransactionTypeConverter.class)
    private PaymentTransactionType paymentTransactionType;

//    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    @Convert(converter = PaymentStatusConverter.class)
    private PaymentStatus paymentStatus;



    @OneToOne(mappedBy = "payments")
    private GoldPurchase goldPurchase;


    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
