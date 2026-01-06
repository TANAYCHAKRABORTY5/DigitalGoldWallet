package com.capgemini.digitalgold.service;

import com.capgemini.digitalgold.dto.AddressDto;
import com.capgemini.digitalgold.dto.UsersDto;
import com.capgemini.digitalgold.entity.Address;
import com.capgemini.digitalgold.entity.PhysicalGoldTransaction;
import com.capgemini.digitalgold.entity.Users;
import com.capgemini.digitalgold.exception.ResourceNotFoundException;
import com.capgemini.digitalgold.repository.AddressRepository;
import com.capgemini.digitalgold.repository.UsersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;
import com.capgemini.digitalgold.repository.UserRepository;
import com.capgemini.digitalgold.repository.RoleRepository;
import com.capgemini.digitalgold.entity.User;
import com.capgemini.digitalgold.entity.Role;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "users")
public class UserServiceImp implements IUserService{

    private final UsersRepository usersRepository;
    private final AddressRepository addressRepository;
    private final ModelMapper mapper;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UsersDto getUsersById(Integer id){
        Users user = usersRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User cannot be found ......"));

        return mapper.map(user,UsersDto.class);
    }

    @Override
    @Cacheable
    public UsersDto addUser(UsersDto u) {
        Users userEntity=mapper.map(u, Users.class);
        Users savedUser=usersRepository.save(userEntity);
        return mapper.map(savedUser, UsersDto.class);
    }

    @Override
//    @CachePut(key = "#id")
    public UsersDto updateUser(Integer id,UsersDto user) {
        Users existingUser=usersRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("User not found"));
        mapper.map(user,existingUser);



        Users updatedUser=usersRepository.save(existingUser);
        return mapper.map(updatedUser, UsersDto.class);
    }

    @Override
    @Cacheable
    public List<UsersDto> getAllUsers() {
        System.out.println("Fetching all users from database...");
        return usersRepository.findAll()
                .stream()
                .map(user -> mapper.map(user, UsersDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(key = "#city")
   public List<UsersDto> getUsersByCity(String city) {
        return usersRepository.findByAddress_City(city)
                .stream()
                .map(user -> mapper.map(user, UsersDto.class))
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(key = "#name")
    public List<UsersDto> getUsersByName(String name) {
        return usersRepository.findByName(name).stream().map((element) -> mapper.map(element, UsersDto.class)).collect(Collectors.toList());
    }


    @Override
    @CachePut(key = "#city")
    public UsersDto updateUserBalance(Integer userId, BigDecimal balance) {
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update balance
        user.setBalance(balance);

        // Save updated entity
        Users updatedUser = usersRepository.save(user);

        // Map Entity → DTO
        return mapper.map(updatedUser, UsersDto.class);
    }


    @Transactional
    @CachePut(key = "#addressId")
    public AddressDto updateUserAddress(Integer userId, Integer addressId, AddressDto addressDto) {
        // Load user
        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Load address
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));

        // Validate relationship (address must be the user's current address)
        // Use the correct getter based on your entity (getId() vs getAddressId())
        Integer userAddressPk = (user.getAddress() != null) ? user.getAddress().getId() : null;
        if (userAddressPk == null || !userAddressPk.equals(addressId)) {
            throw new IllegalArgumentException("Address does not belong to the given user");
        }

        // Map allowed fields from DTO into the existing address entity
        mapper.map(addressDto, address);

        // Persist changes
        Address updated = addressRepository.save(address);

        // Return DTO
        return mapper.map(updated, AddressDto.class);
    }


    //usha

    @Override
    @Cacheable(key = "#userId")
    public BigDecimal getBalanceByUserId(Integer userId) {
        Users user = usersRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        return user.getBalance();
    }

    @Override
    @Cacheable(key = "#state")
    public List<UsersDto> getUsersByState(String state) {
        return usersRepository.findByAddressState(state)
                .stream()
                .map(user -> mapper.map(user, UsersDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public UsersDto promoteUserToAdmin(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }

        // find domain Users entity by email
        Users user = usersRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        Optional<User> authUserOpt = Optional.empty();
        // try by username
        authUserOpt = Optional.ofNullable(null);


        try {
            authUserOpt = Optional.empty();
        } catch (Exception ex) {
            authUserOpt = Optional.empty();
        }

        Optional<User> found = Optional.empty();
        for (User u : userRepository.findAll()) {
            if (u.getEmail() != null && u.getEmail().equalsIgnoreCase(email)) {
                found = Optional.of(u);
                break;
            }
        }

        User authUser;
        if (found.isEmpty()) {
            // No auth user exists for this email: create one with a temporary password and assign ADMIN role
            String tempPassword = UUID.randomUUID().toString().substring(0, 8) + "Aa1!";
            authUser = User.builder()
                    .username(email)
                    .password(passwordEncoder.encode(tempPassword))
                    .email(email)
                    .build();
            // ensure admin role exists
            Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> roleRepository.save(new Role(null, "ROLE_ADMIN")));
            authUser.getRoles().add(adminRole);
            userRepository.save(authUser);
        } else {
            authUser = found.get();
        }

        // ensure ADMIN role is present on auth user
        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> roleRepository.save(new Role(null, "ROLE_ADMIN")));
        if (authUser.getRoles().stream().noneMatch(r -> "ROLE_ADMIN".equals(r.getName()))) {
            authUser.getRoles().add(adminRole);
            userRepository.save(authUser);
        }

        // return updated domain UsersDto
        return mapper.map(user, UsersDto.class);
    }
}
