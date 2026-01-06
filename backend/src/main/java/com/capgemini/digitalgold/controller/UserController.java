package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.*;
import com.capgemini.digitalgold.service.ITransactionHistoryService;
import com.capgemini.digitalgold.service.IUserService;
import com.capgemini.digitalgold.service.UserServiceImp;
import com.capgemini.digitalgold.service.IVirtualGoldHoldingsService;
import com.capgemini.digitalgold.service.IPhysicalGoldTransactionsService;
import com.capgemini.digitalgold.service.PaymentsServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserServiceImp userServiceImp;
    private final ITransactionHistoryService transactionHistoryService;
    private final IVirtualGoldHoldingsService virtualGoldHoldingsService;
    private final PaymentsServiceImpl paymentsService;
    private final IPhysicalGoldTransactionsService physicalGoldTransactionsService;

    @GetMapping("/{id}")
    public ResponseEntity<UsersDto> getById(@PathVariable Integer id){
        return ResponseEntity.ok(userServiceImp.getUsersById(id));
    }

    @PostMapping("/add")
    public ResponseEntity<UsersDto> add(@RequestBody UsersDto users){
        return ResponseEntity.ok(userServiceImp.addUser(users));
    }
    @PutMapping("/update/{id}")
    public ResponseEntity<UsersDto> update(@PathVariable Integer id,@RequestBody UsersDto users){
        return ResponseEntity.ok(userServiceImp.updateUser(id,users));
    }

    //coming form transactionhistory

    @GetMapping("/{userId}/transaction_history")
    public ResponseEntity<List<TransactionHistoryDto>> getUserTransactionHistory(@PathVariable("userId") Integer userId){
        List<TransactionHistoryDto> history = transactionHistoryService.getByUserId(userId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UsersDto>> getAllUsers() {
        List<UsersDto> users = userServiceImp.getAllUsers();
        return ResponseEntity.ok(users);
    }

    // Endpoint to promote a registered domain user to ADMIN (admin-only)
    @PutMapping("/promote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsersDto> promoteUserToAdmin(@RequestParam("email") String email) {
        UsersDto updated = userServiceImp.promoteUserToAdmin(email);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/by_city/{city}")
    public ResponseEntity<List<UsersDto>> getUsersByCity(@PathVariable String city) {
        List<UsersDto> users = userServiceImp.getUsersByCity(city);
        return ResponseEntity.ok(users);
   }

   @GetMapping("name/{name}")
    public ResponseEntity<List<UsersDto>> getUsersByName(@PathVariable("name") String name){
        return ResponseEntity.ok(userServiceImp.getUsersByName(name));
   }

    @PutMapping("/{user_id}/update_balance/{balance}")
    public ResponseEntity<UsersDto> updateBalance(@PathVariable("user_id") Integer userId, @PathVariable("balance") BigDecimal balance) {
        UsersDto updatedUser = userServiceImp.updateUserBalance(userId, balance);
        return ResponseEntity.ok(updatedUser);
    }

    @PutMapping("/{user_id}/update_address/{address_id}")
    public ResponseEntity<AddressDto> updateAddress(
            @PathVariable("user_id") Integer userId,
            @PathVariable("address_id") Integer addressId,
            @Valid @RequestBody AddressDto addressDto) {

        AddressDto updated = userServiceImp.updateUserAddress(userId, addressId, addressDto);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{user_id}/virtual_gold_holdings")
    public ResponseEntity<?> getTotalVirtualGoldHolding(@PathVariable("user_id") Integer userId) {
        // Validate input and return requested error shape on validation failure
        if (userId == null || userId <= 0) {
            Map<String, String> error = Map.of(
                    "timeStamp", LocalDate.now().toString(),
                    "message", "Validation failed"
            );
            return ResponseEntity.badRequest().body(error);
        }

        BigDecimal total = virtualGoldHoldingsService.getTotalVirtualGoldHolding(userId.longValue());
        Map<String, Object> resp = Map.of("totalVirtualGold", total);
        return ResponseEntity.ok(resp);
    }


    @GetMapping("/{user_id}/payments")
    public ResponseEntity<?> getUserPayments(@PathVariable("user_id") Integer userId) {
        // Validate input and return requested error shape on validation failure
        if (userId == null || userId <= 0) {
            Map<String, String> error = Map.of(
                    "timeStamp", LocalDate.now().toString(),
                    "message", "Validation failed"
            );
            return ResponseEntity.badRequest().body(error);
        }

        List<PaymentsDto> payments = paymentsService.getPaymentsByUserId(userId);
        return ResponseEntity.ok(payments);
    }



    //usha

    @GetMapping("check_balance/{user_id}")
    public ResponseEntity<BigDecimal> getBalanceByUserId(@PathVariable("user_id") Integer userId) {
        BigDecimal balance = userServiceImp.getBalanceByUserId(userId);
        return ResponseEntity.ok(balance);
    }

    @GetMapping("/{user_id}/physical_gold_holding")
    public ResponseEntity<?> getTotalPhysicalGoldHolding(@PathVariable("user_id") Integer userId) {
        if (userId == null || userId <= 0) {
            Map<String, String> error = Map.of(
                    "timeStamp", LocalDate.now().toString(),
                    "message", "Validation failed"
            );
            return ResponseEntity.badRequest().body(error);
        }

        java.math.BigDecimal total = physicalGoldTransactionsService.getTotalPhysicalGoldHolding(userId);
        Map<String, Object> resp = Map.of("totalPhysicalGold", total);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/by_state/{state}")
    public ResponseEntity<List<UsersDto>> getUsersByState(@PathVariable String state) {
        List<UsersDto> users = userServiceImp.getUsersByState(state);
        return ResponseEntity.ok(users);
    }


}
