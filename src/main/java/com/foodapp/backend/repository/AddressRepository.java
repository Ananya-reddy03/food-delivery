package com.foodapp.backend.repository;

import com.foodapp.backend.entity.Address;
import com.foodapp.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUserAndIsDeletedFalse(User user);

    Optional<Address> findByIdAndUser(Long id, User user);

    List<Address> findByUserId(UUID userId);

    Optional<Address> findByUserAndIsDefaultTrue(User user);
}
