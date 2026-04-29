package com.foodapp.backend.service;


import com.foodapp.backend.dtos.CreateRiderRequest;
import com.foodapp.backend.entity.*;
import com.foodapp.backend.repository.DeliveryPartnerRepository;
import com.foodapp.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepo;
    private final DeliveryPartnerRepository riderRepo;
    private final PasswordEncoder encoder;

    public String createRider(UUID adminId,
                              CreateRiderRequest req) {

        User admin = userRepo.findById(adminId)
                .orElseThrow(() ->
                        new RuntimeException("Admin not found"));

        if (admin.getRestaurant() == null) {
            throw new RuntimeException(
                    "Admin is not assigned to restaurant"
            );
        }

        String email = req.getEmail().trim().toLowerCase();

        if (userRepo.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        User riderUser = User.builder()
                .username(req.getUsername().trim())
                .email(email)
                .password(encoder.encode(req.getPassword()))
                .role(Role.RIDER)
                .restaurant(admin.getRestaurant())
                .isActive(true)
                .build();

        userRepo.save(riderUser);

        DeliveryPartner rider =
                DeliveryPartner.builder()
                        .user(riderUser)
                        .vehicleType(req.getVehicleType())
                        .vehicleNumber(req.getVehicleNumber())
                        .status(RiderStatus.OFFLINE)
                        .isOnline(false)
                        .build();

        riderRepo.save(rider);

        return "Rider created successfully";
    }
}