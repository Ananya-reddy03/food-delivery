package com.foodapp.backend.repository;

import com.foodapp.backend.entity.DeliveryPartner;
import com.foodapp.backend.entity.RiderStatus;
import com.foodapp.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryPartnerRepository
        extends JpaRepository<DeliveryPartner, Long> {

    Optional<DeliveryPartner> findByUser(User user);

    List<DeliveryPartner> findByStatusAndIsOnlineTrue(
            RiderStatus status
    );

    List<DeliveryPartner> findByStatusAndIsOnlineTrueAndUser_Restaurant_Id(
            RiderStatus status,
            Long restaurantId
    );
}