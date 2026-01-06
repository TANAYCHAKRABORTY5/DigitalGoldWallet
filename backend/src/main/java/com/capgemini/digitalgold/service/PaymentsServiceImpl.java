package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.PaymentsDto;
import com.capgemini.digitalgold.entity.PaymentMethod;
import com.capgemini.digitalgold.entity.PaymentStatus;
import com.capgemini.digitalgold.entity.Payments;
import com.capgemini.digitalgold.entity.Users;
import com.capgemini.digitalgold.exception.ResourceNotFoundException;
import com.capgemini.digitalgold.repository.PaymentsRepository;
import com.capgemini.digitalgold.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "payments")
@EnableCaching
public class PaymentsServiceImpl implements IPaymentsService {

    private final  PaymentsRepository paymentsRepository;
    private  final ModelMapper mapper;
    private final UsersRepository usersRepository;

    @Override
    @Cacheable(value = "payments", key = "#id")
    public PaymentsDto getById(Integer id) {
        Payments payment = paymentsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payments not found with id: " + id));
        return mapper.map(payment, PaymentsDto.class);
    }

    @CacheEvict(allEntries = true)
    public List<PaymentsDto> getAllPayments(){
        return paymentsRepository.findAll().stream().map(payments -> mapper.map(payments,PaymentsDto.class)).collect(Collectors.toList());
    }

    @Override
    @Cacheable(key = "'user_'+#userId")
    public List<PaymentsDto> getPaymentsByUserId(Integer userId) {
        List<Payments> payments = paymentsRepository.findByUserUserId(userId);
        return payments.stream().map(p -> mapper.map(p, PaymentsDto.class)).collect(Collectors.toList());
    }

    @Override
    @CachePut(key = "#result.id")
    public PaymentsDto addPayment(PaymentsDto paymentsDto) {
        // Map DTO → Entity
        Payments payment = mapper.map(paymentsDto, Payments.class);

        Users user = usersRepository.findById(paymentsDto.getUserId()).orElseThrow(() -> new RuntimeException("User not found"));
        payment.setUser(user);
        payment.setCreatedAt(LocalDateTime.now());
        Payments savedPayment = paymentsRepository.save(payment);

        // Map Entity → DTO
        PaymentsDto responseDto = mapper.map(savedPayment, PaymentsDto.class);
        responseDto.setUserId(savedPayment.getUser().getUserId()); // ensure userId is set

        return responseDto;
    }

    @Override
    @Cacheable(key = "'success'")
    public List<PaymentsDto> getSuccessfulPayments() {
        return paymentsRepository.findByPaymentStatus(PaymentStatus.SUCCESS)
                .stream()
                .map(payment -> mapper.map(payment, PaymentsDto.class))
                .collect(Collectors.toList());
    }
    @Override
    @Cacheable(key = "'failed'")
    public List<PaymentsDto> getFailedPayments() {
        List<Payments> failedPayments = paymentsRepository.findByPaymentStatus(PaymentStatus.FAILED);
        return failedPayments.stream()
                .map(payment -> mapper.map(payment, PaymentsDto.class))
                .collect(Collectors.toList());
    }



//usha

    @Override
    @Cacheable(key = "'method_'+#paymentMethod")
    public List<PaymentsDto> getByPaymentMethod(PaymentMethod paymentMethod) {
        List<Payments> payments = paymentsRepository.findByPaymentMethod(paymentMethod);
        return payments.stream().map(p -> mapper.map(p, PaymentsDto.class)).collect(Collectors.toList());
    }




}
