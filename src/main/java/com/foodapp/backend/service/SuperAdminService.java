package com.foodapp.backend.service;


import com.foodapp.backend.dtos.CreateAdminRequest;
import com.foodapp.backend.dtos.CreateRestaurantRequest;
import com.foodapp.backend.entity.Restaurant;
import com.foodapp.backend.entity.Role;
import com.foodapp.backend.entity.User;
import com.foodapp.backend.repository.RestaurantRepository;
import com.foodapp.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SuperAdminService {

    private final RestaurantRepository restaurantRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    public String createRestaurant(CreateRestaurantRequest req) {

        Restaurant restaurant = Restaurant.builder()
                .name(req.getName().trim())
                .phoneNumber(req.getPhoneNumber())
                .email(req.getEmail().trim().toLowerCase())
                .street(req.getStreet())
                .city(req.getCity())
                .state(req.getState())
                .pinCode(req.getPinCode())
                .country(req.getCountry())
                .latitude(req.getLatitude())
                .longitude(req.getLongitude())
                .isOpen(true)
                .build();

        restaurantRepo.save(restaurant);

        return "Restaurant created successfully";
    }

    public String createAdmin(CreateAdminRequest req) {

        String email = req.getEmail().trim().toLowerCase();

        if (userRepo.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        Restaurant restaurant =
                restaurantRepo.findById(req.getRestaurantId())
                        .orElseThrow(() ->
                                new RuntimeException("Restaurant not found"));

        User admin = User.builder()
                .username(req.getUsername().trim())
                .email(email)
                .password(encoder.encode(req.getPassword()))
                .role(Role.ADMIN)
                .restaurant(restaurant)
                .isActive(true)
                .build();

        userRepo.save(admin);

        return "Admin created and assigned successfully";
    }
}