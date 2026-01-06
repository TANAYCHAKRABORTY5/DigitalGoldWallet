package com.capgemini.digitalgold.repository;

import com.capgemini.digitalgold.entity.VirtualGoldHoldings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface VirtualGoldHoldingsRepository extends JpaRepository<VirtualGoldHoldings, Integer> {
    List<VirtualGoldHoldings> findByUserUserIdAndBranchVendorId(Integer userId, Integer vendorId);
    List<VirtualGoldHoldings> findByUser_UserId(Integer userId);







}