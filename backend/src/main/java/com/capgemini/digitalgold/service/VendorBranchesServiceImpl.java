package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.TransactionHistoryDto;
import com.capgemini.digitalgold.dto.VendorBranchesDto;
import com.capgemini.digitalgold.entity.TransactionHistory;
import com.capgemini.digitalgold.entity.VendorBranches;
import com.capgemini.digitalgold.exception.ResourceNotFoundException;
import com.capgemini.digitalgold.repository.TransactionHistoryRepository;
import com.capgemini.digitalgold.repository.VendorBranchesRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "vendorBranches")
@EnableCaching
public class VendorBranchesServiceImpl implements IVendorBranchesService{

    private final VendorBranchesRepository vendorBranchesRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;
    private final ModelMapper mapper;


    @Override
    @Cacheable(key = "#vendorId")
    public List<VendorBranchesDto> getBranchesByVendorId(Integer vendorId) {
        List<VendorBranches> branches=vendorBranchesRepository.findByVendor_Id(vendorId);
        return branches.stream().map(branch -> mapper.map(branch, VendorBranchesDto.class
        )).collect(Collectors.toList());

    }

    public List<VendorBranchesDto> getBranchByCity(String city){
        if(city == null || city.trim().isEmpty()){
            throw new IllegalArgumentException("Invalid City provided");
        }
        List<VendorBranches> branches =  vendorBranchesRepository.findByAddress_CityIgnoreCase(city);

        if(branches.isEmpty()){
            throw new ResourceNotFoundException("No Vendor branches found for city: "+ city);

        }

        return branches.stream()
                .map(branch -> mapper.map(branch,VendorBranchesDto.class))
                .collect(Collectors.toList());

    }


    @Override
    @Cacheable
    public List<VendorBranchesDto> getAllVendorBranches() {
        List<VendorBranches> branches = vendorBranchesRepository.findAll();
        if (branches.isEmpty()) {
            throw new RuntimeException("Validation failed: No vendor branches found");
        }
        return branches.stream()
                .map(branch -> mapper.map(branch, VendorBranchesDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(key = "#state.trim().toLowerCase()")
    public List<VendorBranchesDto> getBranchesByState(String state) {
        // choose one repository method; here we use case-insensitive
        return vendorBranchesRepository.findAllByAddress_StateIgnoreCase(state.trim())
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private VendorBranchesDto toDto(VendorBranches branch) {
        VendorBranchesDto dto = mapper.map(branch, VendorBranchesDto.class);

        if (branch.getVendor() != null) {
            dto.setVendorId(branch.getVendor().getId());
        }
        if (branch.getAddress() != null) {
            dto.setAddressId(branch.getAddress().getId());
        }


        return dto;
    }


//    usha

    @Override
    public void transferQuantity(Integer source_Id, Integer destination_Id, BigDecimal quantity) {
        VendorBranches sourceBranch = vendorBranchesRepository.findById(source_Id)
                .orElseThrow(() -> new RuntimeException("Source branch not found"));
        VendorBranches destinationBranch = vendorBranchesRepository.findById(destination_Id)
                .orElseThrow(() -> new RuntimeException("Destination branch not found"));

        if (sourceBranch.getQuantity().compareTo(quantity) < 0) {
            throw new RuntimeException("Insufficient quantity in source branch");
        }

        sourceBranch.setQuantity(sourceBranch.getQuantity().subtract(quantity));

        destinationBranch.setQuantity(destinationBranch.getQuantity().add(quantity));

        vendorBranchesRepository.save(sourceBranch);
        vendorBranchesRepository.save(destinationBranch);
    }

    @Override
    @Cacheable(key = "#id")
    public VendorBranchesDto getByBranchId(Integer id) {
        VendorBranches vendor=vendorBranchesRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Vendor cannot be found..."));
        return mapper.map(vendor, VendorBranchesDto.class);
    }

    @Override
    @CachePut(key = "#id")
    public VendorBranchesDto updateVendorBranch(Integer id, VendorBranchesDto dto) {
        VendorBranches existingbranch=vendorBranchesRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("User not found"));
        mapper.map(dto, existingbranch);
        VendorBranches updatedBranch = vendorBranchesRepository.save(existingbranch);
        return mapper.map(updatedBranch, VendorBranchesDto.class);
    }



    //usha

    @Override
    @Cacheable(key = "#country")
    public List<VendorBranchesDto> getByCountry(String country) {
        List<VendorBranches> branches =  vendorBranchesRepository.findByAddress_Country(country);
        return branches.stream()
                .map(branch -> mapper.map(branch,VendorBranchesDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(key = "#result.id")
    public VendorBranchesDto addVendorBranch(VendorBranchesDto dto) {
        // basic validation
        if (dto == null) {
            throw new IllegalArgumentException("Validation failed");
        }

        VendorBranches entity = mapper.map(dto, VendorBranches.class);

        // set created_at if not present
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(LocalDateTime.now());
        }

        VendorBranches saved = vendorBranchesRepository.save(entity);
        return mapper.map(saved, VendorBranchesDto.class);
    }


    @Override
    @Cacheable(key = "#branchId")
    public List<TransactionHistoryDto> getTransactionsByBranchId(Integer branchId) {
        List<TransactionHistory> transactionHistories = transactionHistoryRepository.findByBranch_Id(branchId);
        return transactionHistories.stream()
                .map(transactionHistory -> mapper.map(transactionHistory, TransactionHistoryDto.class))
                .collect(Collectors.toList());
    }
}
