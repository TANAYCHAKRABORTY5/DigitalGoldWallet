package com.capgemini.digitalgold.controller;

import com.capgemini.digitalgold.dto.AddressDto;
import com.capgemini.digitalgold.service.IAddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/address")
@RequiredArgsConstructor
public class AddressController {
    private final IAddressService addressService;

    @GetMapping("/{address_id}")
    public ResponseEntity<AddressDto> getAddressById(@PathVariable("address_id") Integer addressId) {
        AddressDto address = addressService.getAddressById(addressId);
        return ResponseEntity.ok(address);
    }


    @GetMapping("/get")
    public ResponseEntity<List<AddressDto>> getAllUsers(){
        List<AddressDto> list = addressService.getAllUsers();
        return ResponseEntity.ok(list);
    }

    @PostMapping("/add")
    public ResponseEntity<AddressDto> addAddress(@RequestBody AddressDto addressDto) {
        AddressDto savedAddress = addressService.addAddress(addressDto);
        return ResponseEntity.ok(savedAddress);
    }

    @PutMapping("/update/{address_id}")
    public ResponseEntity<AddressDto> updateAddress(@PathVariable("address_id") Integer addressId, @RequestBody AddressDto addressDto) {
        AddressDto updated = addressService.updateAddress(addressId, addressDto);
        return ResponseEntity.ok(updated);
    }





}
