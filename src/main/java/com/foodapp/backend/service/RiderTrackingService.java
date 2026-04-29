package com.foodapp.backend.service;

import com.foodapp.backend.dtos.OrderTrackingResponse;
import com.foodapp.backend.dtos.RiderLocationRequest;
import com.foodapp.backend.entity.DeliveryPartner;
import com.foodapp.backend.entity.Order;
import com.foodapp.backend.entity.OrderStatus;
import com.foodapp.backend.entity.User;
import com.foodapp.backend.exception.BadRequestException;
import com.foodapp.backend.exception.ResourceNotFoundException;
import com.foodapp.backend.repository.DeliveryPartnerRepository;
import com.foodapp.backend.repository.OrderRepository;
import com.foodapp.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RiderTrackingService {

    private final UserRepository userRepository;
    private final DeliveryPartnerRepository riderRepo;
    private final OrderRepository orderRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public String updateLocation(
            UUID riderUserId,
            RiderLocationRequest request
    ) {

        // Validate Coordinates
        if (request.getLatitude() == null ||
                request.getLongitude() == null) {

            throw new BadRequestException(
                    "Latitude and Longitude are required"
            );
        }

        if (request.getLatitude() < -90 ||
                request.getLatitude() > 90) {

            throw new BadRequestException(
                    "Invalid latitude value"
            );
        }

        if (request.getLongitude() < -180 ||
                request.getLongitude() > 180) {

            throw new BadRequestException(
                    "Invalid longitude value"
            );
        }

        // Find Rider User
        User user = userRepository.findById(riderUserId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Rider user not found"
                        )
                );

        // Find Rider Profile
        DeliveryPartner rider = riderRepo.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Delivery partner profile not found"
                        )
                );

        // Update Rider Coordinates
        rider.setCurrentLatitude(request.getLatitude());
        rider.setCurrentLongitude(request.getLongitude());
        rider.setLastSeenAt(LocalDateTime.now());

        riderRepo.save(rider);

        // Find Active Order
        Order order = orderRepository
                .findByRiderAndStatus(
                        rider,
                        OrderStatus.OUT_FOR_DELIVERY
                )
                .orElse(null);

        // No active delivery right now
        if (order == null) {
            return "Location updated successfully. No active delivery order.";
        }

        // Push Live Tracking Event
        OrderTrackingResponse response =
                OrderTrackingResponse.builder()
                        .orderId(order.getId())
                        .status(order.getStatus().name())
                        .latitude(rider.getCurrentLatitude())
                        .longitude(rider.getCurrentLongitude())
                        .riderName(rider.getUser().getUsername())
                        .build();

        messagingTemplate.convertAndSend(
                "/topic/orders/" +
                        order.getId() +
                        "/tracking",
                response
        );

        return "Location updated and tracking pushed successfully";
    }
}