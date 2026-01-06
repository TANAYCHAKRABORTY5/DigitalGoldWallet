package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.PhysicalGoldTransactionDto;
import com.capgemini.digitalgold.entity.Address;
import com.capgemini.digitalgold.entity.PhysicalGoldTransaction;
import com.capgemini.digitalgold.entity.VirtualGoldHoldings;
import com.capgemini.digitalgold.repository.AddressRepository;
import com.capgemini.digitalgold.repository.PhysicalGoldTransactionRepository;
import com.capgemini.digitalgold.repository.VirtualGoldHoldingsRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class GoldConversionService {
    private final VirtualGoldHoldingsRepository virtualGoldHoldingsRepository;
    private final PhysicalGoldTransactionRepository physicalGoldTransactionRepository;
    private final AddressRepository addressRepository;
    private final ModelMapper mapper;

    public PhysicalGoldTransactionDto convertToPhysical(Integer holdingId, Integer addressId){
        VirtualGoldHoldings holdings = virtualGoldHoldingsRepository.findById(holdingId).orElseThrow(() -> new IllegalArgumentException("Virtual Gold Holding not found"));

        if (holdings.getQuantity() == null || holdings.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Validation failed: Quantity must be greater than zero");
        }

        PhysicalGoldTransaction transaction = mapper.map(holdings,PhysicalGoldTransaction.class);
        transaction.setCreatedAt(LocalDateTime.now());

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new IllegalArgumentException("Address not found"));
        transaction.setDeliverAddress(address);

        PhysicalGoldTransaction saved = physicalGoldTransactionRepository.save(transaction);

        PhysicalGoldTransactionDto dto = mapper.map(saved, PhysicalGoldTransactionDto.class);
        if (saved.getDeliverAddress() != null) {
            dto.setDeliveryAddressId(saved.getDeliverAddress().getId());
        }
        return dto;

    }

}
