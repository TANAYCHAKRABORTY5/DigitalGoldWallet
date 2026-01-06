package com.capgemini.digitalgold.repository;

import com.capgemini.digitalgold.entity.Vendors;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VendorsRepository extends JpaRepository<Vendors, Integer> {
    Vendors findByVendorName(String vendorName);
}