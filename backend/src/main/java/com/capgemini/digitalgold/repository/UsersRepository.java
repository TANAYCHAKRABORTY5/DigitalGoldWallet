package com.capgemini.digitalgold.repository;

import com.capgemini.digitalgold.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface UsersRepository extends JpaRepository<Users, Integer> {
    List<Users> findByAddress_City(String city);
    List<Users> findByName(String name);

    List<Users> findByAddressState(String state);

    // Find domain user profile by email (used to link authenticated User -> Users)
    Optional<Users> findByEmail(String email);
}