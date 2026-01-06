package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.VirtualGoldHoldingsDto;
import com.capgemini.digitalgold.entity.VirtualGoldHoldings;
import com.capgemini.digitalgold.service.VirtualGoldHoldingsServiceImpl;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/v1/virtual_gold_holding")
@RequiredArgsConstructor
public class VirtualGoldHoldingsController {
    private final VirtualGoldHoldingsServiceImpl virtualGoldHoldingsService;

    @GetMapping("/byuserandvendor/{userId}/{vendorId}")
    public ResponseEntity<List<VirtualGoldHoldingsDto>> getByUserandVendor(@PathVariable Integer userId,@PathVariable Integer vendorId){
        return ResponseEntity.ok(virtualGoldHoldingsService.getByUserAndVendor(userId,vendorId));
    }

    @PostMapping("/add")
    public ResponseEntity<VirtualGoldHoldingsDto> addHolding(@RequestBody VirtualGoldHoldingsDto virtualGoldHoldingsDto){
        return ResponseEntity.ok(virtualGoldHoldingsService.addNewVirtualHolding(virtualGoldHoldingsDto));
    }

    @PutMapping("/update/{Id}")
    public ResponseEntity<VirtualGoldHoldingsDto> updateHolding(@PathVariable Integer Id,@RequestBody VirtualGoldHoldingsDto virtualGoldHoldingsDto){
        return ResponseEntity.ok(virtualGoldHoldingsService.updateVirtualHolding(Id,virtualGoldHoldingsDto));
    }

    @GetMapping("/{holding_id}")
    public ResponseEntity<VirtualGoldHoldingsDto> getHoldingById(@PathVariable Integer holding_id){
        return ResponseEntity.ok(virtualGoldHoldingsService.getHoldingByHolding_id(holding_id));
    }

    @GetMapping("/users/{users_id}")
    public ResponseEntity<List<VirtualGoldHoldingsDto>> getHoldingByUserId(@PathVariable Integer users_id){
        return ResponseEntity.ok(virtualGoldHoldingsService.getHoldingsByUserId(users_id));
    }



    @GetMapping("/")
    public ResponseEntity<List<VirtualGoldHoldingsDto>> getAllVirtualGoldHolding() {
        List<VirtualGoldHoldingsDto> list = virtualGoldHoldingsService.getAllVirtualGoldHoldings();
        return ResponseEntity.ok(list);
    }


    @GetMapping("/virtual_gold_holding/total")
    public ResponseEntity<BigDecimal> getTotalVirtualGoldHolding(@RequestParam Integer userId) {
        if (userId == null || userId <= 0) {
            return ResponseEntity.badRequest().body(BigDecimal.ZERO);
        }
        BigDecimal total = virtualGoldHoldingsService.getTotalVirtualGoldHolding(userId.longValue());
        return ResponseEntity.ok(total);
    }






}
