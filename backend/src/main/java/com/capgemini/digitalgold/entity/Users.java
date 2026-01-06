package com.capgemini.digitalgold.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;


@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    private String email;

    private String name;


    //mapping with address
    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    private Address address;


    private BigDecimal balance;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "user")
    private Set<TransactionHistory> transactionHistories = new HashSet<>();

    @OneToMany(mappedBy = "user")
    private Set<VirtualGoldHoldings> virtualGoldHoldings = new HashSet<>();

    @OneToMany(mappedBy = "user")
    private Set<PhysicalGoldTransaction> physicalGoldTransactions = new HashSet<>();

    @OneToMany(mappedBy = "user")
    private Set<Payments> payments = new HashSet<>();

    @OneToMany(mappedBy = "users")
    private Set<GoldPurchase> goldPurchases = new HashSet<>();

}
