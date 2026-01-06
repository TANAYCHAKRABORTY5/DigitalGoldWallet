package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.AddressDto;

import java.util.List;

public interface IAddressService {
    AddressDto getAddressById(Integer addressId);
    List<AddressDto> getAllUsers();
    AddressDto addAddress(AddressDto addressDto);
    AddressDto updateAddress(Integer addressId, AddressDto addressDto);

}