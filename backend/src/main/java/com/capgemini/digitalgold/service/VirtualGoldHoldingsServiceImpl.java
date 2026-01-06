package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.VirtualGoldHoldingsDto;
import com.capgemini.digitalgold.entity.VirtualGoldHoldings;
import com.capgemini.digitalgold.exception.ResourceNotFoundException;
import com.capgemini.digitalgold.repository.VirtualGoldHoldingsRepository;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "virtualGoldHoldings")
@EnableCaching

public class VirtualGoldHoldingsServiceImpl implements IVirtualGoldHoldingsService {

    private final VirtualGoldHoldingsRepository virtualGoldHoldingsRepository;
    private final ModelMapper mapper;



    @Override
    @Cacheable(key = "'user_'+#userId+'vendor_'+#vendorId")

    public List<VirtualGoldHoldingsDto> getByUserAndVendor(Integer userId, Integer vendorId) {
        List<VirtualGoldHoldings> holdings=virtualGoldHoldingsRepository.findByUserUserIdAndBranchVendorId(userId,vendorId);
        return holdings.stream().map(vgh->mapper.map(vgh, VirtualGoldHoldingsDto.class)).collect(Collectors.toList());

    }

    @Override

    public VirtualGoldHoldingsDto addNewVirtualHolding(VirtualGoldHoldingsDto virtualGoldHoldingsDto){
        VirtualGoldHoldings virtualGoldHoldings = mapper.map(virtualGoldHoldingsDto,VirtualGoldHoldings.class);

        VirtualGoldHoldings saveVirtual = virtualGoldHoldingsRepository.save(virtualGoldHoldings);

        return mapper.map(saveVirtual,VirtualGoldHoldingsDto.class);
    }

    @Override
    @CachePut(key = "#id")

    public VirtualGoldHoldingsDto updateVirtualHolding(Integer id, VirtualGoldHoldingsDto virtualGoldHoldingsDto) {
        VirtualGoldHoldings virtualGoldHoldings = virtualGoldHoldingsRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Virtual Holding with the id is not present : "));

        mapper.map(virtualGoldHoldingsDto,virtualGoldHoldings);

        VirtualGoldHoldings updateVirtual = virtualGoldHoldingsRepository.save(virtualGoldHoldings);


        return mapper.map(updateVirtual,VirtualGoldHoldingsDto.class);
    }

    @Override
    @Cacheable(key = "#holdingId")

    public VirtualGoldHoldingsDto getHoldingByHolding_id(Integer holdingId) {
        if(holdingId == null || holdingId <= 0 ){
            throw  new IllegalArgumentException("Invalid holding_id provided");
        }

        Optional<VirtualGoldHoldings> holding = virtualGoldHoldingsRepository.findById(holdingId);

        VirtualGoldHoldings entity = holding.orElseThrow(() ->
                new ResourceNotFoundException("Virtual Gold holding not found with id : "+holding)
                );

        return mapper.map(entity,VirtualGoldHoldingsDto.class);
    }

    @Override
    @Cacheable(key = "'user_'+#userId")

    public List<VirtualGoldHoldingsDto> getHoldingsByUserId(Integer userId) {
        if(userId == null || userId <= 0){
            throw new IllegalArgumentException("Invalid user_id provided");
        }
        List<VirtualGoldHoldings> holdings = virtualGoldHoldingsRepository.findByUser_UserId(userId);
        if (holdings.isEmpty()) {
            throw new ResourceNotFoundException("No Virtual Gold Holdings found for user_id: " + userId);
        }

        return holdings.stream()
                .map(virtualHolding -> mapper.map(virtualHolding,VirtualGoldHoldingsDto.class))
                .collect(Collectors.toList());
    }





    @Override
    @CacheEvict(allEntries = true)
    public List<VirtualGoldHoldingsDto> getAllVirtualGoldHoldings() {
        List<VirtualGoldHoldings> entities = virtualGoldHoldingsRepository.findAll();
        return entities.stream()
                .map(entity -> mapper.map(entity, VirtualGoldHoldingsDto.class))
                .collect(Collectors.toList());
    }



    @Override
    @Cacheable(key = "'total_'+#userId")

    public BigDecimal getTotalVirtualGoldHolding(Long userId) {
        // Fetch all holdings for the user
        List<VirtualGoldHoldings> holdings = virtualGoldHoldingsRepository.findByUser_UserId(userId.intValue());

        // Sum the quantity
        return holdings.stream()
                .map(VirtualGoldHoldings::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }









}
