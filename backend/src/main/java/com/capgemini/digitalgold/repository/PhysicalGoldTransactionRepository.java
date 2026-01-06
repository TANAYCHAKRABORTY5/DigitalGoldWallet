package com.capgemini.digitalgold.repository;

import com.capgemini.digitalgold.entity.PhysicalGoldTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PhysicalGoldTransactionRepository extends JpaRepository<PhysicalGoldTransaction, Integer> {
    List<PhysicalGoldTransaction> findByBranch_Id(Integer branchId);
    List<PhysicalGoldTransaction> findByUserUserId(Integer userId);

    List<PhysicalGoldTransaction> findAllByDeliverAddress_CityIgnoreCase(String city);


    List<PhysicalGoldTransaction> findByDeliverAddress_State(String state);
}