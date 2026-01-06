package com.capgemini.digitalgold.config;


import com.capgemini.digitalgold.dto.AddressDto;
import com.capgemini.digitalgold.dto.PhysicalGoldTransactionDto;
import com.capgemini.digitalgold.dto.UsersDto;
import com.capgemini.digitalgold.entity.Address;
import com.capgemini.digitalgold.entity.PhysicalGoldTransaction;
import com.capgemini.digitalgold.entity.Users;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();

        mapper.typeMap(UsersDto.class, Users.class)
                .addMappings(m -> m.skip(Users::setUserId));

        mapper.typeMap(AddressDto.class, Address.class)
                .addMappings(m -> m.skip(Address::setId));

        mapper.typeMap(PhysicalGoldTransaction.class, PhysicalGoldTransactionDto.class)
                .addMappings(m -> m.map(src -> src.getDeliverAddress().getId(),
                        PhysicalGoldTransactionDto::setDeliveryAddressId));


        return mapper;

    }
}