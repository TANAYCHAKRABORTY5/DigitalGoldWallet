package com.capgemini.digitalgold.service;


import com.capgemini.digitalgold.dto.AddressDto;
import com.capgemini.digitalgold.dto.PaymentsDto;
import com.capgemini.digitalgold.dto.UsersDto;

import java.math.BigDecimal;
import java.util.List;

public interface IUserService {

    UsersDto getUsersById(Integer id);
    UsersDto addUser(UsersDto u);
    UsersDto updateUser(Integer id,UsersDto user);
    List<UsersDto> getAllUsers();
    List<UsersDto> getUsersByCity(String city);
    List<UsersDto> getUsersByName(String name);
    UsersDto updateUserBalance(Integer userId, BigDecimal balance);
    AddressDto updateUserAddress(Integer userId, Integer addressId, AddressDto addressDto);

    //usha

    BigDecimal getBalanceByUserId(Integer userId);
    List<UsersDto> getUsersByState(String state);

    // Promote a domain user (by email) to ADMIN role
    UsersDto promoteUserToAdmin(String email);

}
