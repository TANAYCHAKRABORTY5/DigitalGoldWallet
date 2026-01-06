package com.capgemini.digitalgold.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "addresses")
public class Address {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    @Column(name = "address_id")
    private Integer id;


    private String street;

    private String city;

    private String state;

    @Column(name = "postal_code")
    private String postalCode;

    private String country;


    //map with user
    @OneToMany(mappedBy = "address")
    private Set<Users> users = new HashSet<>();

    @OneToMany(mappedBy = "address")
    private Set<VendorBranches> vendorBranches = new HashSet<>();

    @OneToMany(mappedBy = "deliverAddress")
    private Set<PhysicalGoldTransaction> deliveries = new HashSet<>();

}
