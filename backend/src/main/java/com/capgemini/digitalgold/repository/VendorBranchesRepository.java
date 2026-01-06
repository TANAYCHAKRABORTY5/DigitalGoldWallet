package com.capgemini.digitalgold.repository;

import com.capgemini.digitalgold.entity.TransactionHistory;
import com.capgemini.digitalgold.entity.VendorBranches;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface VendorBranchesRepository extends JpaRepository<VendorBranches, Integer> {
    List<VendorBranches> findByVendor_Id(Integer vendorId);

    List<VendorBranches> findByAddress_CityIgnoreCase(String city);
   // List<VendorBranches> findByAddress_State(String state);
    List<VendorBranches> findAllByAddress_StateIgnoreCase(String state);


    //usha

    List<VendorBranches> findByAddress_Country(String country);



}



