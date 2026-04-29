package com.foodapp.backend.service;

import com.foodapp.backend.dtos.BranchMenuRequest;
import com.foodapp.backend.dtos.BranchMenuResponse;
import com.foodapp.backend.entity.*;
import com.foodapp.backend.exception.BadRequestException;
import com.foodapp.backend.exception.ResourceNotFoundException;
import com.foodapp.backend.repository.BranchMenuItemRepository;
import com.foodapp.backend.repository.MenuItemRepository;
import com.foodapp.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BranchMenuServiceImpl implements BranchMenuService {

    private final BranchMenuItemRepository branchMenuRepo;
    private final UserRepository userRepository;
    private final MenuItemRepository menuItemRepository;

    @Override
    public BranchMenuResponse addToBranch(
            UUID adminId,
            BranchMenuRequest request
    ) {

        User admin = getAdmin(adminId);

        Long restaurantId = admin.getRestaurant().getId();

        MenuItem menuItem = menuItemRepository.findById(
                request.getMenuItemId()
        ).orElseThrow(() ->
                new ResourceNotFoundException("Menu item not found"));

        boolean exists =
                branchMenuRepo.existsByRestaurantIdAndMenuItemId(
                        restaurantId,
                        request.getMenuItemId()
                );

        if (exists) {
            throw new BadRequestException(
                    "Product already mapped to branch"
            );
        }

        BranchMenuItem item = BranchMenuItem.builder()
                .restaurant(admin.getRestaurant())
                .menuItem(menuItem)
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .preparationTimeMinutes(
                        request.getPreparationTimeMinutes()
                )
                .isAvailable(true)
                .build();

        return map(
                branchMenuRepo.save(item)
        );
    }

    @Override
    public BranchMenuResponse updatePrice(
            UUID adminId,
            Long branchMenuId,
            BigDecimal price
    ) {

        if (price == null ||
                price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Invalid price");
        }

        BranchMenuItem item =
                getOwnedBranchMenu(adminId, branchMenuId);

        item.setPrice(price);

        return map(branchMenuRepo.save(item));
    }

    @Override
    public BranchMenuResponse updateStock(
            UUID adminId,
            Long branchMenuId,
            Integer stock
    ) {

        if (stock == null || stock < 0) {
            throw new BadRequestException("Invalid stock");
        }

        BranchMenuItem item =
                getOwnedBranchMenu(adminId, branchMenuId);

        item.setStockQuantity(stock);

        if (stock == 0) {
            item.setAvailable(false);
        }

        return map(branchMenuRepo.save(item));
    }

    @Override
    public BranchMenuResponse updateAvailability(
            UUID adminId,
            Long branchMenuId,
            boolean available
    ) {

        BranchMenuItem item =
                getOwnedBranchMenu(adminId, branchMenuId);

        item.setAvailable(available);

        return map(branchMenuRepo.save(item));
    }

    @Override
    public List<BranchMenuResponse> getMyBranchMenu(UUID adminId) {

        User admin = getAdmin(adminId);

        return branchMenuRepo.findByRestaurantId(
                        admin.getRestaurant().getId()
                ).stream()
                .map(this::map)
                .toList();
    }

    @Override
    public List<BranchMenuResponse> getPublicBranchMenu(
            Long restaurantId
    ) {

        return branchMenuRepo
                .findByRestaurantIdAndIsAvailableTrue(
                        restaurantId
                ).stream()
                .map(this::map)
                .toList();
    }

    private User getAdmin(UUID adminId) {

        User user = userRepository.findById(adminId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Admin not found"
                        ));

        if (user.getRole() != Role.ADMIN) {
            throw new BadRequestException(
                    "Only admin allowed"
            );
        }

        if (user.getRestaurant() == null) {
            throw new BadRequestException(
                    "Admin has no restaurant assigned"
            );
        }

        return user;
    }

    private BranchMenuItem getOwnedBranchMenu(
            UUID adminId,
            Long branchMenuId
    ) {

        User admin = getAdmin(adminId);

        BranchMenuItem item =
                branchMenuRepo.findById(branchMenuId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Branch menu not found"
                                ));

        if (!item.getRestaurant().getId().equals(
                admin.getRestaurant().getId()
        )) {
            throw new BadRequestException(
                    "Unauthorized branch access"
            );
        }

        return item;
    }

    private BranchMenuResponse map(
            BranchMenuItem item
    ) {

        return BranchMenuResponse.builder()
                .id(item.getId())
                .restaurantId(
                        item.getRestaurant().getId()
                )
                .menuItemId(
                        item.getMenuItem().getId()
                )
                .menuItemName(
                        item.getMenuItem().getName()
                )
                .imageUrl(
                        item.getMenuItem().getImageUrl()
                )
                .price(item.getPrice())
                .stockQuantity(
                        item.getStockQuantity()
                )
                .isAvailable(
                        item.isAvailable()
                )
                .preparationTimeMinutes(
                        item.getPreparationTimeMinutes()
                )
                .isVeg(
                        item.getMenuItem().isVeg()
                )
                .categoryId(
                        item.getMenuItem()
                                .getCategory()
                                .getId()
                )
                .build();
    }
}
