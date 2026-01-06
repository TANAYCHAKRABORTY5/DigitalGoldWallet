package com.capgemini.digitalgold.controller;


import com.capgemini.digitalgold.dto.VendorsDto;
import com.capgemini.digitalgold.service.IVendorsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/vendor")
@RequiredArgsConstructor  // injects VendorsService via constructor
public class VendorsController {
    private final IVendorsService vendorsService;


    //Get vendor by ID
    @GetMapping("/{vendor_id}")
    public VendorsDto getVendorById(@PathVariable Integer vendor_id){
        return vendorsService.getVendorById(vendor_id);
    }

    @GetMapping
    public List<VendorsDto> getAll(){
        return vendorsService.getAll();
    }

    @PutMapping("/{vendor_id}/total_gold_quantity/{quantity}")
    public ResponseEntity<VendorsDto> updateTotalGoldQuantity(
            @PathVariable("vendor_id") Integer vendorId,
            @PathVariable("quantity") BigDecimal quantity) {

        VendorsDto dto = vendorsService.updateTotalGoldQuantity(vendorId, quantity);



        return ResponseEntity.ok(dto);
    }
    @PostMapping("/add")
    public ResponseEntity<VendorsDto> add(@RequestBody VendorsDto vendors){
        return ResponseEntity.ok(vendorsService.addVendor(vendors));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<VendorsDto> updateVendor(
            @PathVariable("id") Integer id,
            @RequestBody VendorsDto vendorDto) {
        VendorsDto updatedVendor = vendorsService.updateVendor(id, vendorDto);
        return ResponseEntity.ok(updatedVendor);
    }


    //usha

    @GetMapping("/name/{vendor_name}")
    public ResponseEntity<VendorsDto> getByVendorName(@PathVariable("vendor_name") String vendorName) {
        VendorsDto vendor = vendorsService.getByVendorName(vendorName);
        return ResponseEntity.ok(vendor);
    }

    @PutMapping("/new_current_gold_price/{new_price}")
    public ResponseEntity<Map<String, String>> updateCurrentGoldPrice(@PathVariable("new_price") BigDecimal newGoldPrice) {
        vendorsService.updateCurrentGoldPrice(newGoldPrice);
        return ResponseEntity.ok(Map.of(
                "timeStamp", LocalDate.now().toString(),
                "message", "All Vendor Current gold Price updated successfully"
        ));

    }
}
