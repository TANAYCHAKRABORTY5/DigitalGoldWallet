package com.capgemini.digitalgold.entity;

import com.capgemini.digitalgold.converters.TransactionStatusConverter;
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
@Table(name= "transaction_history")
public class TransactionHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private Users user;

    @ManyToOne
    @JoinColumn(name = "branch_id")
    private VendorBranches branch;

//    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type")
    @Convert(converter = TransactionTypeConverter.class)
    private TransactionType transactionType;



    @Column(name = "transaction_status")
    @Convert(converter = TransactionStatusConverter.class)
    private TransactionStatus transactionStatus;



    private BigDecimal quantity;
    private BigDecimal amount;

    @Column(name = "created_at")
    private LocalDateTime createdAt;




}
