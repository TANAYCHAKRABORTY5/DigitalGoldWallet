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
@Table(name = "vendors")
public class Vendors {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vendor_id")
    private Integer id;

    @Column(name = "vendor_name")
    private String vendorName;

    private String description;

    @Column(name = "contact_person_name")
    private String contactPersonName;

    @Column(name = "contact_email")
    private String email;

    @Column(name = "contact_phone")
    private String contactPhone;

    @Column(name = "website_Url")
    private String websiteUrl;

    @Column(name = "total_gold_quantity")
    private BigDecimal totalGoldQuantity;

    @Column(name = "current_gold_price")
    private BigDecimal currentGoldPrice;

    @Column(name = "created_at")
    private LocalDateTime createdAt;


    @OneToMany(mappedBy = "vendor")
    private Set<VendorBranches> vendorBranches = new HashSet<>();
}

