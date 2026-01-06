package com.capgemini.digitalgold.repository;

import com.capgemini.digitalgold.entity.GoldPurchase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoldPurchaseRepository extends JpaRepository<GoldPurchase, Integer> {
}