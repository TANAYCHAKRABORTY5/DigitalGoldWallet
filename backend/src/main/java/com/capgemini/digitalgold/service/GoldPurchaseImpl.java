package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.GoldPurchaseDto;
import com.capgemini.digitalgold.entity.GoldPurchase;
import com.capgemini.digitalgold.repository.GoldPurchaseRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import com.capgemini.digitalgold.entity.Users;
import com.capgemini.digitalgold.entity.User;
import com.capgemini.digitalgold.entity.Payments;
import com.capgemini.digitalgold.repository.UsersRepository;
import com.capgemini.digitalgold.repository.UserRepository;
import com.capgemini.digitalgold.repository.PaymentsRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GoldPurchaseImpl implements IGoldPurchase{

    private final GoldPurchaseRepository goldPurchaseRepository;
    private final ModelMapper mapper;
    private final UsersRepository usersRepository;
    private final UserRepository userRepository;
    private final PaymentsRepository paymentsRepository;




    @Override
    public GoldPurchaseDto purchaseGold(GoldPurchaseDto goldPurchaseDto) {
        // Map incoming DTO to entity
        GoldPurchase goldPurchase = mapper.map(goldPurchaseDto, GoldPurchase.class);

        // Server-side timestamp
        goldPurchase.setCreatedAt(LocalDateTime.now());

        // Attach payment if provided
        if (goldPurchaseDto.getPaymentId() != null) {
            Optional<Payments> paymentOpt = paymentsRepository.findById(goldPurchaseDto.getPaymentId());
            Payments payment = paymentOpt.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment not found: " + goldPurchaseDto.getPaymentId()));
            goldPurchase.setPayments(payment);
        }

        // Get authenticated principal
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            // Return 401 Unauthorized rather than 403 Forbidden for unauthenticated requests
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }

        String username = auth.getName();

        // Load auth user (User entity) and resolve domain Users record by email
        Optional<User> authUserOpt = userRepository.findByUsername(username);
        User authUser = authUserOpt.orElseThrow(() -> new RuntimeException("Authenticated user not found: " + username));

        Optional<Users> purchaserOpt = usersRepository.findByEmail(authUser.getEmail());
        Users purchaser = purchaserOpt.orElseThrow(() -> new RuntimeException("No domain Users record for email: " + authUser.getEmail()));

        // Attach purchaser to purchase and save
        goldPurchase.setUsers(purchaser);

        GoldPurchase savedPurchase = goldPurchaseRepository.save(goldPurchase);
        GoldPurchaseDto resultDto = mapper.map(savedPurchase, GoldPurchaseDto.class);
        // Ensure paymentId is present in returned DTO
        resultDto.setPaymentId(savedPurchase.getPayments() == null ? null : savedPurchase.getPayments().getId());
        return resultDto;
    }
}
