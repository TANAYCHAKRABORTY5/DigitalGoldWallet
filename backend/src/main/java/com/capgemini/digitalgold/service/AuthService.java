package com.capgemini.digitalgold.service;


import com.capgemini.digitalgold.dto.AuthRequest;
import com.capgemini.digitalgold.dto.AuthResponse;
import com.capgemini.digitalgold.dto.RegisterRequest;
import com.capgemini.digitalgold.entity.Role;
import com.capgemini.digitalgold.entity.User;
import com.capgemini.digitalgold.repository.RoleRepository;
import com.capgemini.digitalgold.repository.UserRepository;
import com.capgemini.digitalgold.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "auth")
@EnableCaching
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthResponse login(AuthRequest req){
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(),req.getPassword())
        );
        UserDetails ud = (UserDetails) authentication.getPrincipal();
        String token = jwtUtil.generateToken(ud);
        return new AuthResponse(token);
    }

//    public AuthResponse register(RegisterRequest req) {
//        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
//            throw new RuntimeException("Username already taken");
//        }
//        User u = User.builder()
//                .username(req.getUsername())
//                .password(passwordEncoder.encode(req.getPassword()))
//                .email(req.getEmail())
//                .build();
//
//        // assign default role ROLE_USER
//        Role userRole = roleRepository.findByName("ROLE_USER").orElseGet(() -> roleRepository.save(new Role(null, "ROLE_USER")));
//        u.getRoles().add(userRole);
//        userRepository.save(u);
//
//        UserDetails ud = new org.springframework.security.core.userdetails.User(u.getUsername(), u.getPassword(),
//                u.getRoles().stream().map(r -> new SimpleGrantedAuthority(r.getName())).collect(Collectors.toSet()));
//        String token = jwtUtil.generateToken(ud);
//        return new AuthResponse(token);
//    }

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            throw new RuntimeException("Username already taken");
        }

        User u = User.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .email(req.getEmail())
                .build();

        // ✅ assign role based on request
        String roleName = "ROLE_" + (req.getRole() == null ? "CUSTOMER" : req.getRole().toUpperCase());
        Role role = roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(new Role(null, roleName)));

        u.getRoles().add(role);
        userRepository.save(u);

        UserDetails ud = new org.springframework.security.core.userdetails.User(
                u.getUsername(),
                u.getPassword(),
                u.getRoles().stream()
                        .map(r -> new SimpleGrantedAuthority(r.getName()))
                        .collect(Collectors.toSet())
        );

        String token = jwtUtil.generateToken(ud);
        return new AuthResponse(token);
    }
}
