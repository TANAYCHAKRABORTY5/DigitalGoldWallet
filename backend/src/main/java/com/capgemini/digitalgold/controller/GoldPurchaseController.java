package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.GoldPurchaseDto;
import com.capgemini.digitalgold.service.IGoldPurchase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/gold_purchase")
@RequiredArgsConstructor
public class GoldPurchaseController {

    private final IGoldPurchase goldPurchase;

    @PostMapping("/add")
    public ResponseEntity<GoldPurchaseDto> purchaseGold(@Valid @RequestBody GoldPurchaseDto gold){
        return ResponseEntity.ok(goldPurchase.purchaseGold(gold));
    }

}
