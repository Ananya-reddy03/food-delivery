package com.foodapp.backend.repository;

import com.foodapp.backend.entity.Otp;
import com.foodapp.backend.entity.OtpType;
import com.foodapp.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);



}