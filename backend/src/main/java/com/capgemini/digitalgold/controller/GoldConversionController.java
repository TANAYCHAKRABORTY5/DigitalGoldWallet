package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.PhysicalGoldTransactionDto;
import com.capgemini.digitalgold.service.GoldConversionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/virtual_gold_holding")
public class GoldConversionController {

    private final GoldConversionService conversionService;

    public GoldConversionController(GoldConversionService conversionService) {
        this.conversionService = conversionService;
    }

    @PostMapping("/convertToPhysical/{holding_id}/{deliveryId}")
    public ResponseEntity<?> convertToPhysical(@PathVariable("holding_id") Integer holdingId,@PathVariable Integer deliveryId) {
        try {
            PhysicalGoldTransactionDto dto = conversionService.convertToPhysical(holdingId,deliveryId);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "timeStamp", LocalDate.now().toString(),
                    "message", "Validation failed: " + e.getMessage()
            ));
        }
    }
}
