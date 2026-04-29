package com.foodapp.backend.service;

import com.foodapp.backend.dtos.WishlistItemResponse;
import com.foodapp.backend.dtos.WishlistResponse;
import com.foodapp.backend.entity.BranchMenuItem;
import com.foodapp.backend.entity.MenuItem;
import com.foodapp.backend.entity.Wishlist;
import com.foodapp.backend.entity.WishlistItem;
import com.foodapp.backend.exception.BadRequestException;
import com.foodapp.backend.exception.ResourceNotFoundException;
import com.foodapp.backend.repository.BranchMenuItemRepository;
import com.foodapp.backend.repository.MenuItemRepository;
import com.foodapp.backend.repository.WishlistItemRepository;
import com.foodapp.backend.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final MenuItemRepository menuItemRepository;
    private final BranchMenuItemRepository branchMenuItemRepository;

    // ================= GET =================
    @Transactional(readOnly = true)
    public WishlistResponse getWishlist(UUID userId) {

        Wishlist wishlist = wishlistRepository
                .findByUserId(userId)
                .orElse(null);

        if (wishlist == null) {
            return WishlistResponse.builder()
                    .wishlistId(null)
                    .itemCount(0)
                    .items(List.of())
                    .build();
        }

        List<WishlistItem> items =
                wishlistItemRepository
                        .findByWishlistId(wishlist.getId());

        return convertToResponse(wishlist, items);
    }

    // ================= ADD =================
    @Transactional
    public void addToWishlist(
            UUID userId,
            Long menuItemId
    ) {

        Wishlist wishlist =
                getOrCreateWishlist(userId);

        if (wishlistItemRepository
                .existsByWishlistIdAndMenuItemId(
                        wishlist.getId(),
                        menuItemId
                )) {

            throw new BadRequestException(
                    "Item already in wishlist"
            );
        }

        MenuItem menuItem =
                menuItemRepository.findById(menuItemId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Menu item not found"
                                ));

        WishlistItem item =
                WishlistItem.builder()
                        .wishlist(wishlist)
                        .menuItem(menuItem)
                        .build();

        wishlistItemRepository.save(item);

        updateCount(wishlist);
    }

    // ================= REMOVE =================
    @Transactional
    public void removeFromWishlist(
            UUID userId,
            Long menuItemId
    ) {

        Wishlist wishlist =
                getOrCreateWishlist(userId);

        WishlistItem item =
                wishlistItemRepository
                        .findByWishlistIdAndMenuItemId(
                                wishlist.getId(),
                                menuItemId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Item not found"
                                ));

        wishlistItemRepository.delete(item);

        updateCount(wishlist);
    }

    // ================= CLEAR =================
    @Transactional
    public void clearWishlist(UUID userId) {

        Wishlist wishlist =
                getOrCreateWishlist(userId);

        wishlistItemRepository
                .deleteByWishlistId(wishlist.getId());

        updateCount(wishlist);
    }

    // ================= HELPERS =================

    private Wishlist getOrCreateWishlist(UUID userId) {

        return wishlistRepository
                .findByUserId(userId)
                .orElseGet(() -> {

                    Wishlist wishlist =
                            Wishlist.builder()
                                    .userId(userId)
                                    .itemCount(0)
                                    .build();

                    return wishlistRepository.save(wishlist);
                });
    }

    private void updateCount(Wishlist wishlist) {

        int count =
                (int) wishlistItemRepository
                        .countByWishlistId(
                                wishlist.getId()
                        );

        wishlist.setItemCount(count);

        wishlistRepository.save(wishlist);
    }

    private WishlistResponse convertToResponse(
            Wishlist wishlist,
            List<WishlistItem> items
    ) {

        return WishlistResponse.builder()
                .wishlistId(wishlist.getId())
                .itemCount(wishlist.getItemCount())
                .items(
                        items.stream()
                                .map(this::convertToItemResponse)
                                .toList()
                )
                .build();
    }

    private WishlistItemResponse convertToItemResponse(
            WishlistItem item
    ) {

        MenuItem menuItem = item.getMenuItem();

        if (menuItem == null) {
            return WishlistItemResponse.builder()
                    .id(item.getId())
                    .name("Item removed")
                    .addedAt(item.getAddedAt())
                    .build();
        }

        BigDecimal minPrice =
                branchMenuItemRepository
                        .findAll()
                        .stream()
                        .filter(b ->
                                b.getMenuItem()
                                        .getId()
                                        .equals(menuItem.getId())
                        )
                        .map(BranchMenuItem::getPrice)
                        .min(BigDecimal::compareTo)
                        .orElse(BigDecimal.ZERO);

        return WishlistItemResponse.builder()
                .id(item.getId())
                .menuItemId(menuItem.getId())
                .name(menuItem.getName())
                .imageUrl(menuItem.getImageUrl())
                .price(minPrice)
                .isVeg(menuItem.isVeg())
                .addedAt(item.getAddedAt())
                .build();
    }
}