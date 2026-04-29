package com.foodapp.backend.service;

import com.foodapp.backend.dtos.CartItemResponse;
import com.foodapp.backend.dtos.CartResponse;
import com.foodapp.backend.entity.*;
import com.foodapp.backend.exception.BadRequestException;
import com.foodapp.backend.exception.ResourceNotFoundException;
import com.foodapp.backend.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final MenuItemRepository menuItemRepository;
    private final BranchMenuItemRepository branchMenuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    @Override
    public CartResponse getCart(UUID userId) {
        Cart cart = getCartByUser(userId);
        return mapToResponse(cart);
    }

    @Override
    public CartResponse addToCart(
            UUID userId,
            Long restaurantId,
            Long menuItemId
    ) {

        User user = getUser(userId);

        Cart cart = getOrCreateCart(user);

        Restaurant restaurant =
                getRestaurant(restaurantId);

        MenuItem menuItem =
                getMenuItem(menuItemId);

        BranchMenuItem branchItem =
                branchMenuItemRepository
                        .findByRestaurantIdAndMenuItemId(
                                restaurantId,
                                menuItemId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Product not available in branch"
                                ));

        if (!branchItem.isAvailable()) {
            throw new BadRequestException(
                    "Item unavailable"
            );
        }

        if (branchItem.getStockQuantity() <= 0) {
            throw new BadRequestException(
                    "Out of stock"
            );
        }

        validateSingleBranchCart(cart, restaurantId);

        CartItem item =
                cartItemRepository
                        .findByCartAndMenuItemAndRestaurant(
                                cart,
                                menuItem,
                                restaurant
                        )
                        .orElse(null);

        if (item != null) {
            return updateQuantity(
                    userId,
                    restaurantId,
                    menuItemId,
                    1
            );
        }

        item = CartItem.builder()
                .cart(cart)
                .restaurant(restaurant)
                .menuItem(menuItem)
                .quantity(1)
                .priceAtTime(branchItem.getPrice())
                .subtotal(branchItem.getPrice())
                .build();

        cartItemRepository.save(item);

        recalculateCart(cart);

        return mapToResponse(cart);
    }

    @Override
    public CartResponse updateQuantity(
            UUID userId,
            Long restaurantId,
            Long menuItemId,
            int delta
    ) {

        Cart cart = getCartByUser(userId);

        Restaurant restaurant =
                getRestaurant(restaurantId);

        MenuItem menuItem =
                getMenuItem(menuItemId);

        BranchMenuItem branchItem =
                branchMenuItemRepository
                        .findByRestaurantIdAndMenuItemId(
                                restaurantId,
                                menuItemId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Branch product missing"
                                ));

        CartItem item =
                cartItemRepository
                        .findByCartAndMenuItemAndRestaurant(
                                cart,
                                menuItem,
                                restaurant
                        )
                        .orElse(null);

        if (item == null) {

            if (delta < 0) {
                return mapToResponse(cart);
            }

            throw new ResourceNotFoundException(
                    "Item not in cart"
            );
        }

        int newQty = item.getQuantity() + delta;

        if (newQty <= 0) {

            cartItemRepository.delete(item);

        } else {

            if (newQty > branchItem.getStockQuantity()) {
                throw new BadRequestException(
                        "Stock limit exceeded"
                );
            }

            item.setQuantity(newQty);

            item.setSubtotal(
                    item.getPriceAtTime()
                            .multiply(
                                    BigDecimal.valueOf(newQty)
                            )
            );

            cartItemRepository.save(item);
        }

        recalculateCart(cart);

        return mapToResponse(cart);
    }

    @Override
    public CartResponse removeItem(
            UUID userId,
            Long restaurantId,
            Long menuItemId
    ) {

        Cart cart = getCartByUser(userId);

        CartItem item =
                getCartItem(
                        cart,
                        restaurantId,
                        menuItemId
                );

        cartItemRepository.delete(item);

        recalculateCart(cart);

        return mapToResponse(cart);
    }

    @Override
    public void clearCart(UUID userId) {

        Cart cart = getCartByUser(userId);

        List<CartItem> items =
                cartItemRepository.findByCart(cart);

        cartItemRepository.deleteAll(items);

        cart.setTotalAmount(BigDecimal.ZERO);
        cart.setTotalItems(0);

        cartRepository.save(cart);
    }

    // ----------------------------------
    // HELPERS
    // ----------------------------------

    private void validateSingleBranchCart(
            Cart cart,
            Long restaurantId
    ) {

        List<CartItem> items =
                cartItemRepository.findByCart(cart);

        if (!items.isEmpty()) {

            Long existingRestaurantId =
                    items.get(0)
                            .getRestaurant()
                            .getId();

            if (!existingRestaurantId.equals(
                    restaurantId
            )) {
                throw new BadRequestException(
                        "Cart can contain only one restaurant items"
                );
            }
        }
    }

    private Cart getOrCreateCart(User user) {

        return cartRepository.findByUser(user)
                .orElseGet(() ->
                        cartRepository.save(
                                Cart.builder()
                                        .user(user)
                                        .totalAmount(BigDecimal.ZERO)
                                        .totalItems(0)
                                        .build()
                        )
                );
    }

    private Cart getCartByUser(UUID userId) {
        return getOrCreateCart(getUser(userId));
    }

    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        ));
    }

    private Restaurant getRestaurant(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Restaurant not found"
                        ));
    }

    private MenuItem getMenuItem(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Menu item not found"
                        ));
    }

    private CartItem getCartItem(
            Cart cart,
            Long restaurantId,
            Long menuItemId
    ) {

        return cartItemRepository
                .findByCartAndMenuItemAndRestaurant(
                        cart,
                        getMenuItem(menuItemId),
                        getRestaurant(restaurantId)
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Item not in cart"
                        ));
    }

    private void recalculateCart(Cart cart) {

        List<CartItem> items =
                cartItemRepository.findByCart(cart);

        BigDecimal total = BigDecimal.ZERO;
        int totalItems = 0;

        for (CartItem item : items) {

            total = total.add(
                    item.getSubtotal()
            );

            totalItems += item.getQuantity();
        }

        cart.setTotalAmount(total);
        cart.setTotalItems(totalItems);

        cartRepository.save(cart);
    }

    private CartResponse mapToResponse(Cart cart) {

        List<CartItem> items =
                cartItemRepository.findByCart(cart);

        List<CartItemResponse> responses =
                items.stream()
                        .map(item ->
                                CartItemResponse.builder()
                                        .menuItemId(
                                                item.getMenuItem().getId()
                                        )
                                        .restaurantId(
                                                item.getRestaurant().getId()
                                        )
                                        .restaurantName(
                                                item.getRestaurant().getName()
                                        )
                                        .name(
                                                item.getMenuItem().getName()
                                        )
                                        .imageUrl(
                                                item.getMenuItem().getImageUrl()
                                        )
                                        .isVeg(
                                                item.getMenuItem().isVeg()
                                        )
                                        .price(
                                                item.getPriceAtTime()
                                        )
                                        .quantity(
                                                item.getQuantity()
                                        )
                                        .subtotal(
                                                item.getSubtotal()
                                        )
                                        .build()
                        ).toList();

        return CartResponse.builder()
                .cartId(cart.getId())
                .userId(cart.getUser().getId())
                .totalItems(cart.getTotalItems())
                .totalAmount(cart.getTotalAmount())
                .items(responses)
                .build();
    }
}