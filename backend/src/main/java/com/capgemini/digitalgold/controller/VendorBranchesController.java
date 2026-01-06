package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.TransactionHistoryDto;
import com.capgemini.digitalgold.dto.VendorBranchesDto;
import com.capgemini.digitalgold.entity.VendorBranches;
import com.capgemini.digitalgold.service.VendorBranchesServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/v1/vendor_branches")
@RequiredArgsConstructor
public class VendorBranchesController {

    private final VendorBranchesServiceImpl vendorBranchesService;

    @GetMapping("/by_vendor/{vendorId}")
    public ResponseEntity<List<VendorBranchesDto>> getBranchesByVendorId(@PathVariable Integer vendorId){
        return ResponseEntity.ok(vendorBranchesService.getBranchesByVendorId(vendorId));
    }

    @GetMapping("/by_city/{city}")
    public ResponseEntity<List<VendorBranchesDto>> getBranchesByCity(@PathVariable String city){
        return ResponseEntity.ok(vendorBranchesService.getBranchByCity(city));
    }

    @GetMapping("/")
    public ResponseEntity<List<VendorBranchesDto>> getAllVendorBranches() {
        List<VendorBranchesDto> branches = vendorBranchesService.getAllVendorBranches();
        return ResponseEntity.ok(branches);
    }


    @GetMapping("/by_state/{state}")
    public ResponseEntity<List<VendorBranchesDto>> getVendorBranchesByState(@PathVariable String state) {
        return ResponseEntity.ok(vendorBranchesService.getBranchesByState(state));
    }


    //usha

    @PostMapping("/transfer/{source_Id}/{destination_Id}")
    public ResponseEntity<String> transferQuantity(
            @PathVariable("source_Id") Integer source_Id,
            @PathVariable("destination_Id") Integer destination_Id,
            @RequestParam BigDecimal quantity) {

        vendorBranchesService.transferQuantity(source_Id, destination_Id, quantity);
        return ResponseEntity.ok("Vendor Branch transfer was successfully");
    }

    @GetMapping("/{branch_id}")
    public ResponseEntity<VendorBranchesDto> getByBranchId(@PathVariable("branch_id") Integer id){
        return ResponseEntity.ok(vendorBranchesService.getByBranchId(id));
    }

    @PutMapping("/update/{branch_id}")
    public ResponseEntity<VendorBranchesDto> updateVendorBranch(@PathVariable("branch_id") Integer id, @RequestBody VendorBranchesDto dto){
        return ResponseEntity.ok(vendorBranchesService.updateVendorBranch(id,dto));
    }



//usha
    @GetMapping("/by_country/{country}")
    public ResponseEntity<List<VendorBranchesDto>> getByCountry(@PathVariable String country){
        return ResponseEntity.ok(vendorBranchesService.getByCountry(country));
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, String>> addVendorBranch(@RequestBody VendorBranchesDto dto) {
        // basic validation
        if (dto == null || (dto.getVendorId() == null && dto.getAddressId() == null)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "timeStamp", LocalDate.now().toString(),
                    "message", "Validation failed"
            ));
        }

        vendorBranchesService.addVendorBranch(dto);

        return ResponseEntity.ok(Map.of(
                "timeStamp", LocalDate.now().toString(),
                "message", "Vendor Branch added successfully"
        ));
    }

    @GetMapping("/transactions/{branchId}")
    public List<TransactionHistoryDto> getTransactionsByBranch(@PathVariable Integer branchId) {
        return vendorBranchesService.getTransactionsByBranchId(branchId);
    }
}
