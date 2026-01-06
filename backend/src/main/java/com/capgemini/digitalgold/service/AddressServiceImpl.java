package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.AddressDto;
import com.capgemini.digitalgold.dto.UsersDto;
import com.capgemini.digitalgold.entity.Address;
import com.capgemini.digitalgold.entity.Users;
import com.capgemini.digitalgold.exception.ResourceNotFoundException;
import com.capgemini.digitalgold.repository.AddressRepository;
import com.capgemini.digitalgold.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "addresses")
@EnableCaching
public class AddressServiceImpl implements IAddressService {

    private final AddressRepository addressRepository;

    private final ModelMapper mapper;

    @Override
    @Cacheable(key="#addressId")
    public AddressDto getAddressById(Integer addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Validation failed: Address not found for id " + addressId));

        return mapper.map(address, AddressDto.class);
    }


    @Cacheable
    public List<AddressDto> getAllUsers(){
        return addressRepository.findAll().stream()
                .map(address -> mapper.map(address,AddressDto.class)).collect(Collectors.toList());
    }

    @Override
    @Cacheable
    public AddressDto addAddress(AddressDto addressDto) {
        Address address = mapper.map(addressDto, Address.class);
        Address savedAddress = addressRepository.save(address);
        return mapper.map(savedAddress, AddressDto.class);
    }

    @Override
    @CachePut(key = "#addressId")
    public AddressDto updateAddress(Integer addressId, AddressDto addressDto) {
        Address existingAddress = addressRepository.findById(addressId)
                .orElseThrow(() -> new RuntimeException("Validation failed: Address not found for id " + addressId));

        mapper.map(addressDto, existingAddress);

        Address updated = addressRepository.save(existingAddress);
        return mapper.map(updated, AddressDto.class);
    }



}