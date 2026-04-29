package com.foodapp.backend.repository;

import com.foodapp.backend.entity.Otp;
import com.foodapp.backend.entity.OtpType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OtpRepository extends JpaRepository<Otp, UUID> {
    Optional<Otp> findTopByEmailOrderByExpiryTimeDesc(String email);
    Optional<Otp> findTopByEmailAndTypeOrderByExpiryTimeDesc(String email, OtpType type);
}
