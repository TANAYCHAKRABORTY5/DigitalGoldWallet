package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.UsersDto;
import com.capgemini.digitalgold.dto.VendorsDto;
import com.capgemini.digitalgold.entity.Users;
import com.capgemini.digitalgold.entity.Vendors;
import com.capgemini.digitalgold.exception.ResourceNotFoundException;
import com.capgemini.digitalgold.repository.UsersRepository;
import com.capgemini.digitalgold.repository.VendorsRepository;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "vendors")
@EnableCaching
public class VendorsServiceImp implements IVendorsService{
    private final VendorsRepository vendorsRepository;
    private final ModelMapper mapper;

    @Cacheable(key = "#id")
    public VendorsDto getVendorById(Integer id){

        Vendors vendor=vendorsRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Vendor cannot be found..."));
     return mapper.map(vendor,VendorsDto.class);
    }

    @Override
    @CacheEvict(allEntries = true)
    public List<VendorsDto> getAll() {
        List<Vendors> vendors=vendorsRepository.findAll();
        return vendors.stream().map(vendor->mapper.map(vendor, VendorsDto.class)).collect(Collectors.toList());
    }

    @Override
    @CachePut(key = "#vendorId")
    public VendorsDto updateTotalGoldQuantity(Integer vendorId, BigDecimal quantity) {
        Vendors vendor = vendorsRepository.findById(vendorId)
                .orElseThrow(() -> new IllegalArgumentException("Validation failed: Vendor not found"));

        if (quantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Validation failed: Quantity cannot be negative");
        }

        vendor.setTotalGoldQuantity(quantity);
        Vendors updated = vendorsRepository.save(vendor);


        return mapper.map(updated, VendorsDto.class);


    }


    @Override
    @CachePut(key = "#result.id")
    public VendorsDto addVendor(VendorsDto vendorsDto) {
        // Map DTO -> Entity
        Vendors entity = mapper.map(vendorsDto, Vendors.class);

        // Persist
        Vendors saved = vendorsRepository.save(entity);

        // Map Entity -> DTO
        return mapper.map(saved, VendorsDto.class);
    }

    @Override
    @CachePut(key = "#id")
    public VendorsDto updateVendor(Integer id, VendorsDto vendorDto) {
        Vendors existingVendor = vendorsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found with id: " + id));

        // Use mapper to update fields from DTO to entity
        mapper.map(vendorDto, existingVendor);

        Vendors updatedVendor = vendorsRepository.save(existingVendor);
        return mapper.map(updatedVendor, VendorsDto.class);
    }


    //usha

    @Override
    @Cacheable(key = "'name_'+#vendorName")
    public VendorsDto getByVendorName(String vendorName) {
        Vendors vendor=vendorsRepository.findByVendorName(vendorName);
        return mapper.map(vendor,VendorsDto.class);
    }

    @Override
    @CacheEvict(allEntries = true)
    public void updateCurrentGoldPrice(BigDecimal newGoldPrice) {
        List<Vendors> vendors = vendorsRepository.findAll();
        vendors.forEach(v -> v.setCurrentGoldPrice(newGoldPrice));
        vendorsRepository.saveAll(vendors);
    }
}
