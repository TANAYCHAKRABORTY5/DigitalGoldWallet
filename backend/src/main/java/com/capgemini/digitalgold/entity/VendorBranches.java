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
@Table(name = "vendor_branches")
public class VendorBranches {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "branch_id")
    private Integer id;

    //mapping with vendors to be done
    @ManyToOne
    @JoinColumn(name = "vendor_id")
    private Vendors vendor;

    @ManyToOne
    @JoinColumn(name = "address_id")
    private Address address;

    private BigDecimal quantity;

    @JoinColumn(name = "created_at")
    private LocalDateTime createdAt;


    @OneToMany(mappedBy = "branch")
    private Set<TransactionHistory> transactionHistories = new HashSet<>();

    @OneToMany(mappedBy = "branch")
    private Set<VirtualGoldHoldings> virtualGoldHoldings = new HashSet<>();

    @OneToMany(mappedBy = "branch")
    private Set<PhysicalGoldTransaction> physicalGoldTransactions = new HashSet<>();
}
