package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.PhysicalGoldTransactionDto;
import com.capgemini.digitalgold.service.PhysicalGoldTransactionsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/physical_gold_transactions")
@RequiredArgsConstructor
public class PhysicalGoldTransactionsController {
    private final PhysicalGoldTransactionsServiceImpl physicalGoldTransactionsService;

    @GetMapping("/getbyid/{transactionId}")
    public PhysicalGoldTransactionDto getById(Integer transactionId){
        return physicalGoldTransactionsService.getById(transactionId);
    }

    @PostMapping("/add")
    public ResponseEntity<PhysicalGoldTransactionDto> addPgt(@RequestBody PhysicalGoldTransactionDto pgt){
        return ResponseEntity.ok(physicalGoldTransactionsService.addPgt(pgt));
    }

    @PutMapping("/update/{transactionId}")
    public ResponseEntity<PhysicalGoldTransactionDto> updatePhysicalGoldTransaction(
            @PathVariable Integer transactionId,
            @RequestBody PhysicalGoldTransactionDto transaction) {

        PhysicalGoldTransactionDto updatedTransaction =
                physicalGoldTransactionsService.updatePhysicalGoldTransaction(transactionId, transaction);

        return ResponseEntity.ok(updatedTransaction);
    }

    @GetMapping("/by_branch/{branch_id}")
    public ResponseEntity<List<PhysicalGoldTransactionDto>> getTransactionsByBranchId(@PathVariable Integer branch_id){
        return ResponseEntity.ok(physicalGoldTransactionsService.getTransactionsByBranchId(branch_id));
    }

    @GetMapping("/byUser/{user_id}")
    public ResponseEntity<List<PhysicalGoldTransactionDto>> getPhysicalGoldTransactionsByUserId(@PathVariable("user_id") Integer userId) {
        List<PhysicalGoldTransactionDto> transactions = physicalGoldTransactionsService.getPhysicalGoldTransactionsByUserId(userId);
        return ResponseEntity.ok(transactions);
    }


    @GetMapping("/by_delivery_city/{city}")
    public ResponseEntity<List<PhysicalGoldTransactionDto>> getAllByDeliveryCity(@PathVariable String city) {
        return ResponseEntity.ok(physicalGoldTransactionsService.getAllByDeliveryCity(city));
    }


    //usha

    @GetMapping("/")
    public ResponseEntity<List<PhysicalGoldTransactionDto>> getAllPayments(){
        List<PhysicalGoldTransactionDto> list = physicalGoldTransactionsService.getAll();
        return ResponseEntity.ok(list);
    }



    @GetMapping("/by_delivery_state/{state}")
    public ResponseEntity<List<PhysicalGoldTransactionDto>> getByDeliveryState(@PathVariable String state){
        List<PhysicalGoldTransactionDto> states = physicalGoldTransactionsService.getByDeliveryState(state);
        return ResponseEntity.ok(states);
    }

}
