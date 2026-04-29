package com.foodapp.backend.service;

import com.foodapp.backend.dtos.*;
import com.foodapp.backend.entity.*;
import com.foodapp.backend.exception.BadRequestException;
import com.foodapp.backend.exception.ResourceNotFoundException;
import com.foodapp.backend.exception.UnauthorizedException;
import com.foodapp.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final CouponRepository couponRepository;
    private final ReviewRepository reviewRepository;
    private final BranchMenuItemRepository branchMenuItemRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;

    @Override
    public OrderResponse placeOrderCOD(
            UUID userId,
            Long addressId,
            String couponCode
    ) {
        return placeOrder(
                userId,
                addressId,
                couponCode,
                PaymentMethod.COD,
                PaymentStatus.SUCCESS
        );
    }

    @Override
    public OrderResponse placeOrderAfterPayment(
            UUID userId,
            Long addressId,
            String couponCode
    ) {
        return placeOrder(
                userId,
                addressId,
                couponCode,
                PaymentMethod.ONLINE,
                PaymentStatus.SUCCESS
        );
    }

    private OrderResponse placeOrder(
            UUID userId,
            Long addressId,
            String couponCode,
            PaymentMethod paymentMethod,
            PaymentStatus paymentStatus
    ) {

        User user = getUser(userId);

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        List<CartItem> cartItems =
                cartItemRepository.findByCart(cart);

        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        Address address =
                addressRepository.findByIdAndUser(
                        addressId,
                        user
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Address not found"
                        ));

        Restaurant restaurant =
                cartItems.get(0).getRestaurant();

        Order order = Order.builder()
                .orderNumber(generateOrderNumber())
                .user(user)
                .address(address)
                .restaurant(restaurant)
                .status(OrderStatus.PLACED)
                .paymentMethod(paymentMethod)
                .paymentStatus(paymentStatus)
                .build();

        mapAddressSnapshot(order, address);

        List<OrderItem> orderItems = cartItems.stream()
                .map(ci -> {

                    MenuItem menuItem = ci.getMenuItem();

                    BranchMenuItem branchItem =
                            branchMenuItemRepository
                                    .findByRestaurantIdAndMenuItemId(
                                            ci.getRestaurant().getId(),
                                            menuItem.getId()
                                    )
                                    .orElseThrow(() ->
                                            new BadRequestException(
                                                    menuItem.getName()
                                                            + " not available in branch"
                                            ));

                    if (!branchItem.isAvailable()) {
                        throw new BadRequestException(
                                menuItem.getName()
                                        + " unavailable"
                        );
                    }

                    if (branchItem.getStockQuantity()
                            < ci.getQuantity()) {
                        throw new BadRequestException(
                                menuItem.getName()
                                        + " out of stock"
                        );
                    }

                    BigDecimal subtotal =
                            branchItem.getPrice()
                                    .multiply(
                                            BigDecimal.valueOf(
                                                    ci.getQuantity()
                                            )
                                    );

                    return OrderItem.builder()
                            .order(order)
                            .menuItem(menuItem)
                            .quantity(ci.getQuantity())
                            .priceAtTime(branchItem.getPrice())
                            .subtotal(subtotal)
                            .build();

                }).toList();

        BigDecimal total = orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal deliveryFee =
                total.compareTo(new BigDecimal("200")) < 0
                        ? new BigDecimal("100")
                        : BigDecimal.ZERO;

        Coupon coupon = null;
        BigDecimal discount = BigDecimal.ZERO;

        if (couponCode != null &&
                !couponCode.isBlank()) {

            coupon = couponRepository
                    .findByCode(
                            couponCode.toUpperCase()
                    )
                    .orElseThrow(() ->
                            new BadRequestException(
                                    "Invalid coupon"
                            ));

            discount = applyCoupon(
                    coupon,
                    total
            );

            coupon.setUsedCount(
                    coupon.getUsedCount() + 1
            );

            couponRepository.save(coupon);
        }

        BigDecimal finalAmount =
                total.subtract(discount)
                        .add(deliveryFee);

        order.setTotalAmount(total);
        order.setDiscountAmount(discount);
        order.setDeliveryFee(deliveryFee);
        order.setFinalAmount(finalAmount);
        order.setCoupon(coupon);
        order.setOrderItems(orderItems);

        Order saved =
                orderRepository.save(order);

        cartItemRepository.deleteAll(cartItems);

        cart.setTotalAmount(BigDecimal.ZERO);
        cart.setTotalItems(0);

        cartRepository.save(cart);

        return mapToResponse(saved);
    }

    @Override
    public OrderResponse updateOrderStatus(
            Long orderId,
            OrderStatus newStatus
    ) {

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Order not found"
                                ));

        OrderStatus current =
                order.getStatus();

        if (!isValidTransition(current, newStatus)) {
            throw new BadRequestException(
                    "Invalid transition"
            );
        }

        if (newStatus == OrderStatus.CONFIRMED) {

            for (OrderItem item :
                    order.getOrderItems()) {

                BranchMenuItem branchItem =
                        branchMenuItemRepository
                                .findByRestaurantIdAndMenuItemId(
                                        order.getRestaurant().getId(),
                                        item.getMenuItem().getId()
                                )
                                .orElseThrow(() ->
                                        new BadRequestException(
                                                "Branch item missing"
                                        ));

                if (branchItem.getStockQuantity()
                        < item.getQuantity()) {
                    throw new BadRequestException(
                            item.getMenuItem().getName()
                                    + " out of stock"
                    );
                }

                branchItem.setStockQuantity(
                        branchItem.getStockQuantity()
                                - item.getQuantity()
                );

                if (branchItem.getStockQuantity() == 0) {
                    branchItem.setAvailable(false);
                }
            }
        }

        order.setStatus(newStatus);

        if (newStatus == OrderStatus.DELIVERED) {
            order.setDeliveredAt(
                    LocalDateTime.now()
            );
        }

        return mapToResponse(
                orderRepository.save(order)
        );
    }

    @Override
    public OrderResponse cancelOrder(
            UUID userId,
            Long orderId
    ) {

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Order not found"
                                ));

        if (!order.getUser()
                .getId()
                .equals(userId)) {
            throw new UnauthorizedException(
                    "Unauthorized"
            );
        }

        if (order.getStatus()
                != OrderStatus.PLACED) {
            throw new BadRequestException(
                    "Cannot cancel now"
            );
        }

        order.setStatus(
                OrderStatus.CANCELLED
        );

        return mapToResponse(
                orderRepository.save(order)
        );
    }

    @Override
    public Page<OrderResponse> getUserOrders(
            UUID userId,
            int page,
            int size
    ) {

        User user = getUser(userId);

        Pageable pageable =
                PageRequest.of(page, size);

        return orderRepository
                .findByUserOrderByCreatedAtDesc(
                        user,
                        pageable
                )
                .map(this::mapToResponse);
    }

    @Override
    public OrderResponse getOrderById(
            UUID userId,
            Long orderId
    ) {

        Order order =
                orderRepository.findById(orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Order not found"
                                ));

        if (!order.getUser()
                .getId()
                .equals(userId)) {
            throw new UnauthorizedException(
                    "Unauthorized"
            );
        }

        return mapToResponse(order);
    }

    @Override
    public OrderResponse autoAssignNearestRider(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.READY_FOR_PICKUP) {
            throw new BadRequestException(
                    "Order must be READY_FOR_PICKUP"
            );
        }

        Restaurant restaurant = order.getRestaurant();

        List<DeliveryPartner> riders =
                deliveryPartnerRepository
                        .findByStatusAndIsOnlineTrueAndUser_Restaurant_Id(
                                RiderStatus.AVAILABLE,
                                restaurant.getId()
                        );

        if (riders.isEmpty()) {
            throw new BadRequestException(
                    "No riders available nearby"
            );
        }

        DeliveryPartner nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (DeliveryPartner rider : riders) {

            if (rider.getCurrentLatitude() == null ||
                    rider.getCurrentLongitude() == null) {
                continue;
            }

            double distance = calculateDistance(
                    restaurant.getLatitude(),
                    restaurant.getLongitude(),
                    rider.getCurrentLatitude(),
                    rider.getCurrentLongitude()
            );

            if (distance < minDistance) {
                minDistance = distance;
                nearest = rider;
            }
        }

        if (nearest == null) {
            throw new BadRequestException(
                    "No riders with live location found"
            );
        }

        order.setRider(nearest);
        order.setAssignedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.ASSIGNED);

        nearest.setStatus(RiderStatus.ASSIGNED);

        orderRepository.save(order);
        deliveryPartnerRepository.save(nearest);

        return mapToResponse(order);
    }

    private double calculateDistance(
            Double lat1,
            Double lon1,
            Double lat2,
            Double lon2
    ) {

        final int R = 6371;

        double latDistance =
                Math.toRadians(lat2 - lat1);

        double lonDistance =
                Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(latDistance / 2) *
                        Math.sin(latDistance / 2)
                        +
                        Math.cos(Math.toRadians(lat1)) *
                                Math.cos(Math.toRadians(lat2)) *
                                Math.sin(lonDistance / 2) *
                                Math.sin(lonDistance / 2);

        double c =
                2 * Math.atan2(
                        Math.sqrt(a),
                        Math.sqrt(1 - a)
                );

        return R * c;
    }

    @Override
    public OrderResponse pickupOrder(
            UUID riderUserId,
            Long orderId
    ) {

        User riderUser = getUser(riderUserId);

        DeliveryPartner rider =
                deliveryPartnerRepository
                        .findByUser(riderUser)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Rider not found"
                                ));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"
                        ));

        if (order.getRider() == null ||
                !order.getRider().getId().equals(rider.getId())) {

            throw new UnauthorizedException(
                    "Order not assigned to you"
            );
        }

        if (order.getStatus() != OrderStatus.READY_FOR_PICKUP &&
                order.getStatus() != OrderStatus.ASSIGNED) {

            throw new BadRequestException(
                    "Order not ready for pickup"
            );
        }

        order.setStatus(OrderStatus.PICKED_UP);
        order.setPickedUpAt(LocalDateTime.now());

        rider.setStatus(RiderStatus.DELIVERING);

        return mapToResponse(orderRepository.save(order));
    }

    @Override
    public OrderResponse deliverOrder(
            UUID riderUserId,
            Long orderId
    ) {

        User riderUser = getUser(riderUserId);

        DeliveryPartner rider =
                deliveryPartnerRepository
                        .findByUser(riderUser)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Rider not found"
                                ));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found"
                        ));

        if (order.getRider() == null ||
                !order.getRider().getId().equals(rider.getId())) {

            throw new UnauthorizedException(
                    "Order not assigned to you"
            );
        }

        if (order.getStatus() != OrderStatus.PICKED_UP &&
                order.getStatus() != OrderStatus.OUT_FOR_DELIVERY) {

            throw new BadRequestException(
                    "Cannot deliver now"
            );
        }

        order.setStatus(OrderStatus.DELIVERED);
        order.setDeliveredAt(LocalDateTime.now());

        rider.setStatus(RiderStatus.AVAILABLE);

        return mapToResponse(orderRepository.save(order));
    }

    @Override
    public List<OrderResponse> getRestaurantOrders(
            Long restaurantId
    ) {
        return orderRepository
                .findByRestaurantIdOrderByCreatedAtDesc(
                        restaurantId
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    @Override
    public List<OrderResponse> getRiderOrders(
            UUID riderUserId
    ) {

        User riderUser = getUser(riderUserId);

        DeliveryPartner rider =
                deliveryPartnerRepository
                        .findByUser(riderUser)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Rider not found"
                                ));

        return orderRepository
                .findByRiderIdOrderByCreatedAtDesc(
                        rider.getId()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "User not found"
                        ));
    }

    private String generateOrderNumber() {
        return "ORD-" +
                System.currentTimeMillis();
    }

    private boolean isValidTransition(
            OrderStatus current,
            OrderStatus next
    ) {

        return switch (current) {

            case PLACED ->
                    next == OrderStatus.CONFIRMED ||
                            next == OrderStatus.CANCELLED;

            case CONFIRMED ->
                    next == OrderStatus.PREPARING;

            case PREPARING ->
                    next == OrderStatus.READY_FOR_PICKUP;

            case READY_FOR_PICKUP ->
                    next == OrderStatus.ASSIGNED;

            case ASSIGNED ->
                    next == OrderStatus.PICKED_UP;

            case PICKED_UP ->
                    next == OrderStatus.OUT_FOR_DELIVERY;

            case OUT_FOR_DELIVERY ->
                    next == OrderStatus.DELIVERED;

            default -> false;
        };
    }

    private BigDecimal applyCoupon(
            Coupon coupon,
            BigDecimal total
    ) {

        if (!coupon.isActive()) {
            throw new BadRequestException(
                    "Coupon inactive"
            );
        }

        if (coupon.getValidTill()
                .isBefore(LocalDateTime.now())) {
            throw new BadRequestException(
                    "Coupon expired"
            );
        }

        BigDecimal discount;

        if (coupon.getDiscountType()
                == CouponType.PERCENTAGE) {

            discount = total
                    .multiply(
                            coupon.getDiscountValue()
                    )
                    .divide(
                            new BigDecimal("100")
                    );

        } else {
            discount =
                    coupon.getDiscountValue();
        }

        if (coupon.getMaxDiscount() != null) {
            discount =
                    discount.min(
                            coupon.getMaxDiscount()
                    );
        }

        return discount;
    }

    private void mapAddressSnapshot(
            Order order,
            Address address
    ) {

        order.setDeliveryFullName(
                address.getFullName()
        );
        order.setDeliveryPhone(
                address.getPhoneNumber()
        );
        order.setDeliveryStreet(
                address.getStreet()
        );
        order.setDeliveryCity(
                address.getCity()
        );
        order.setDeliveryState(
                address.getState()
        );
        order.setDeliveryPinCode(
                address.getPinCode()
        );
        order.setDeliveryCountry(
                address.getCountry()
        );
    }

    private OrderResponse mapToResponse(
            Order o
    ) {

        List<OrderItemResponse> items =
                o.getOrderItems().stream()
                        .map(i ->
                                OrderItemResponse.builder()
                                        .menuItemId(
                                                i.getMenuItem().getId()
                                        )
                                        .name(
                                                i.getMenuItem().getName()
                                        )
                                        .imageUrl(
                                                i.getMenuItem().getImageUrl()
                                        )
                                        .isVeg(
                                                i.getMenuItem().isVeg()
                                        )
                                        .price(
                                                i.getPriceAtTime()
                                        )
                                        .quantity(
                                                i.getQuantity()
                                        )
                                        .subtotal(
                                                i.getSubtotal()
                                        )
                                        .build()
                        ).toList();

        DeliveryAddressResponse address =
                DeliveryAddressResponse.builder()
                        .fullName(
                                o.getDeliveryFullName()
                        )
                        .phone(
                                o.getDeliveryPhone()
                        )
                        .street(
                                o.getDeliveryStreet()
                        )
                        .city(
                                o.getDeliveryCity()
                        )
                        .state(
                                o.getDeliveryState()
                        )
                        .pinCode(
                                o.getDeliveryPinCode()
                        )
                        .country(
                                o.getDeliveryCountry()
                        )
                        .build();

        return OrderResponse.builder()
                .orderId(o.getId())
                .orderNumber(o.getOrderNumber())
                .status(o.getStatus())
                .paymentMethod(o.getPaymentMethod())
                .paymentStatus(o.getPaymentStatus())
                .totalAmount(o.getTotalAmount())
                .discountAmount(o.getDiscountAmount())
                .deliveryFee(o.getDeliveryFee())
                .finalAmount(o.getFinalAmount())
                .placedAt(o.getPlacedAt())
                .deliveryAddress(address)
                .items(items)
                .build();
    }
}



//package com.foodapp.backend.service;
//
//
//import com.foodapp.backend.dtos.*;
//import com.foodapp.backend.entity.*;
//import com.foodapp.backend.exception.BadRequestException;
//import com.foodapp.backend.exception.ResourceNotFoundException;
//import com.foodapp.backend.exception.UnauthorizedException;
//import com.foodapp.backend.repository.*;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//@Transactional
//public class OrderServiceImpl implements OrderService {
//
//    private final CartRepository cartRepository;
//    private final CartItemRepository cartItemRepository;
//    private final OrderRepository orderRepository;
//    private final AddressRepository addressRepository;
//    private final UserRepository userRepository;
//    private final CouponRepository couponRepository;
//    private final ReviewRepository reviewRepository;
//
//    @Override
//    public OrderResponse placeOrderCOD(UUID userId, Long addressId, String couponCode) {
//
//        User user = getUser(userId);
//
//        Cart cart = cartRepository.findByUser(user)
//                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
//
//        List<CartItem> cartItems = cartItemRepository.findByCart(cart);
//
//        if (cartItems.isEmpty()) {
//            throw new RuntimeException("Cart is empty");
//        }
//
//        Address address = addressRepository.findByIdAndUser(addressId, user)
//                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
//
//        Order order = Order.builder()
//                .orderNumber(generateOrderNumber())
//                .user(user)
//                .address(address)
//                .status(OrderStatus.PLACED)
//                .paymentMethod(PaymentMethod.COD)
//                .paymentStatus(PaymentStatus.SUCCESS)
//                .build();
//
//        mapAddressSnapshot(order, address);
//
//        List<OrderItem> orderItems = cartItems.stream().map(ci -> {
//            MenuItem menuItem = ci.getMenuItem();
//
//            if (!menuItem.isAvailable() || menuItem.getStockQuantity() < ci.getQuantity()) {
//                throw new ResourceNotFoundException(menuItem.getName() + " is out of stock");
//            }
//
//            return OrderItem.builder()
//                    .order(order)
//                    .menuItem(menuItem)
//                    .quantity(ci.getQuantity())
//                    .priceAtTime(ci.getPriceAtTime())
//                    .subtotal(ci.getSubtotal())
//                    .build();
//
//        }).toList();
//
//        BigDecimal total = orderItems.stream()
//                .map(OrderItem::getSubtotal)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//        // DELIVERY
//        BigDecimal deliveryFee = total.compareTo(new BigDecimal("200")) < 0
//                ? new BigDecimal("100")
//                : BigDecimal.ZERO;
//
//        // COUPON
//        Coupon coupon = null;
//        BigDecimal discount = BigDecimal.ZERO;
//
//        if (couponCode != null && !couponCode.isBlank()) {
//
//            coupon = couponRepository.findByCode(couponCode.toUpperCase())
//                    .orElseThrow(() -> new BadRequestException("Invalid coupon"));
//
//            discount = applyCoupon(coupon, total);
//
//            coupon.setUsedCount(coupon.getUsedCount() + 1);
//            couponRepository.save(coupon);
//        }
//
//        BigDecimal finalAmount = total.subtract(discount).add(deliveryFee);
//
//        order.setTotalAmount(total);
//        order.setDiscountAmount(discount);
//        order.setDeliveryFee(deliveryFee);
//        order.setFinalAmount(finalAmount);
//        order.setCoupon(coupon);
//        order.setOrderItems(orderItems);
//
//        Order savedOrder = orderRepository.save(order);
//
////        // STOCK
////        cartItems.forEach(ci -> {
////            MenuItem m = ci.getMenuItem();
////            m.setStockQuantity(m.getStockQuantity() - ci.getQuantity());
////        });
//
//        // CLEAR CART
//        cartItemRepository.deleteAll(cartItems);
//        cart.setTotalAmount(BigDecimal.ZERO);
//        cart.setTotalItems(0);
//        cartRepository.save(cart);
//
//        return mapToResponse(savedOrder);
//    }
//
//    @Override
//    public OrderResponse placeOrderAfterPayment(UUID userId, Long addressId, String couponCode) {
//
//        User user = getUser(userId);
//
//        Cart cart = cartRepository.findByUser(user)
//                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
//
//        List<CartItem> cartItems = cartItemRepository.findByCart(cart);
//
//        if (cartItems.isEmpty()) {
//            throw new ResourceNotFoundException("Cart is empty");
//        }
//
//        Address address = addressRepository.findByIdAndUser(addressId, user)
//                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
//
//        Order order = Order.builder()
//                .orderNumber(generateOrderNumber())
//                .user(user)
//                .address(address)
//                .status(OrderStatus.PLACED)
//                .paymentMethod(PaymentMethod.ONLINE)
//                .paymentStatus(PaymentStatus.SUCCESS)
//                .build();
//
//        mapAddressSnapshot(order, address);
//
//        List<OrderItem> orderItems = cartItems.stream().map(ci -> {
//
//            MenuItem menuItem = ci.getMenuItem();
//
//            if (!menuItem.isAvailable() || menuItem.getStockQuantity() < ci.getQuantity()) {
//                throw new ResourceNotFoundException(menuItem.getName() + " is out of stock");
//            }
//
//            return OrderItem.builder()
//                    .order(order)
//                    .menuItem(menuItem)
//                    .quantity(ci.getQuantity())
//                    .priceAtTime(ci.getPriceAtTime())
//                    .subtotal(ci.getSubtotal())
//                    .build();
//
//        }).toList();
//
//        BigDecimal total = orderItems.stream()
//                .map(OrderItem::getSubtotal)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//        // DELIVERY
//        BigDecimal deliveryFee = total.compareTo(new BigDecimal("200")) < 0
//                ? new BigDecimal("100")
//                : BigDecimal.ZERO;
//
//        // COUPON
//        Coupon coupon = null;
//        BigDecimal discount = BigDecimal.ZERO;
//
//        if (couponCode != null && !couponCode.isBlank()) {
//
//            coupon = couponRepository.findByCode(couponCode.toUpperCase())
//                    .orElseThrow(() -> new BadRequestException("Invalid coupon"));
//
//            discount = applyCoupon(coupon, total);
//
//            coupon.setUsedCount(coupon.getUsedCount() + 1);
//            couponRepository.save(coupon);
//        }
//
//        BigDecimal finalAmount = total.subtract(discount).add(deliveryFee);
//
//        order.setTotalAmount(total);
//        order.setDiscountAmount(discount);
//        order.setDeliveryFee(deliveryFee);
//        order.setFinalAmount(finalAmount);
//        order.setCoupon(coupon);
//        order.setOrderItems(orderItems);
//
//        Order savedOrder = orderRepository.save(order);
//
////        // STOCK
////        cartItems.forEach(ci -> {
////            MenuItem m = ci.getMenuItem();
////            m.setStockQuantity(m.getStockQuantity() - ci.getQuantity());
////        });
//
//        // CLEAR CART
//        cartItemRepository.deleteAll(cartItems);
//        cart.setTotalAmount(BigDecimal.ZERO);
//        cart.setTotalItems(0);
//        cartRepository.save(cart);
//
//        return mapToResponse(savedOrder);
//    }
//
//    @Override
//    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
//
//        Order order = orderRepository.findById(orderId)
//                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
//
//        OrderStatus currentStatus = order.getStatus();
//
//        if (currentStatus == OrderStatus.CONFIRMED && newStatus == OrderStatus.CONFIRMED) {
//            throw new BadRequestException("Already confirmed");
//        }
//
//        if (!isValidTransition(currentStatus, newStatus)) {
//            throw new BadRequestException(
//                    "Invalid status transition from " + currentStatus + " to " + newStatus
//            );
//        }
//
//        //  STOCK REDUCE ON CONFIRM
//        if (newStatus == OrderStatus.CONFIRMED) {
//
//            for (OrderItem item : order.getOrderItems()) {
//                MenuItem menuItem = item.getMenuItem();
//
//                if (menuItem.getStockQuantity() < item.getQuantity()) {
//                    throw new BadRequestException(menuItem.getName() + " is out of stock");
//                }
//
//                menuItem.setStockQuantity(
//                        menuItem.getStockQuantity() - item.getQuantity()
//                );
//            }
//        }
//
////        // ✅ STOCK RESTORE ON CANCEL
////        if (newStatus == OrderStatus.CANCELLED &&
////                currentStatus == OrderStatus.CONFIRMED) {
////
////            for (OrderItem item : order.getOrderItems()) {
////                MenuItem menuItem = item.getMenuItem();
////
////                menuItem.setStockQuantity(
////                        menuItem.getStockQuantity() + item.getQuantity()
////                );
////            }
////        }
//
//        order.setStatus(newStatus);
//
//        if (newStatus == OrderStatus.DELIVERED) {
//            order.setDeliveredAt(LocalDateTime.now());
//        }
//
//        return mapToResponse(orderRepository.save(order));
//    }
//
//    @Override
//    public OrderResponse cancelOrder(UUID userId, Long orderId) {
//
//        Order order = orderRepository.findById(orderId)
//                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
//
//        if (!order.getUser().getId().equals(userId)) {
//            throw new UnauthorizedException("Unauthorized");
//        }
//
//        if (order.getStatus() == OrderStatus.CANCELLED) {
//            throw new BadRequestException("Order already cancelled");
//        }
//
//        // ✅ ONLY ALLOWED BEFORE CONFIRM
//        if (order.getStatus() != OrderStatus.PLACED) {
//            throw new BadRequestException("Order cannot be cancelled after confirmation");
//        }
//
//        order.setStatus(OrderStatus.CANCELLED);
//
//        return mapToResponse(orderRepository.save(order));
//    }
//    private boolean isValidTransition(OrderStatus current, OrderStatus next) {
//
//        return switch (current) {
//
//            case PLACED -> next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
//
//            case CONFIRMED -> next == OrderStatus.PREPARING || next == OrderStatus.CANCELLED;
//
//            case PREPARING -> next == OrderStatus.OUT_FOR_DELIVERY;
//
//            case OUT_FOR_DELIVERY -> false;
//
//            case DELIVERED, CANCELLED -> false; // final states
//
//            default -> false;
//        };
//    }
//
//    @Override
//    public OrderResponse markOrderAsDelivered(UUID userId, Long orderId) {
//
//        Order order = orderRepository.findById(orderId)
//                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
//
//        if (!order.getUser().getId().equals(userId)) {
//            throw new UnauthorizedException("Unauthorized");
//        }
//
//        if (order.getStatus() != OrderStatus.OUT_FOR_DELIVERY) {
//            throw new BadRequestException("Order is not out for delivery");
//        }
//
//        order.setStatus(OrderStatus.DELIVERED);
//        order.setDeliveredAt(LocalDateTime.now());
//
//        return mapToResponse(orderRepository.save(order));
//    }
//
//    private BigDecimal applyCoupon(Coupon coupon, BigDecimal total) {
//
//        if (!coupon.isActive()) {
//            throw new BadRequestException("Coupon inactive");
//        }
//
//        if (coupon.getValidTill().isBefore(LocalDateTime.now())) {
//            throw new BadRequestException("Coupon expired");
//        }
//
//        if (coupon.getUsageLimit() != null &&
//                coupon.getUsedCount() >= coupon.getUsageLimit()) {
//            throw new BadRequestException("Coupon usage exceeded");
//        }
//
//        if (total.compareTo(coupon.getMinOrderAmount()) < 0) {
//            throw new BadRequestException("Minimum order amount not met");
//        }
//
//        BigDecimal discount;
//
//        if (coupon.getDiscountType() == CouponType.PERCENTAGE) {
//            discount = total.multiply(coupon.getDiscountValue())
//                    .divide(new BigDecimal("100"));
//        } else {
//            discount = coupon.getDiscountValue();
//        }
//
//        if (coupon.getMaxDiscount() != null) {
//            discount = discount.min(coupon.getMaxDiscount());
//        }
//
//        return discount;
//    }
//
//    @Override
//    public Page<OrderResponse> getUserOrders(UUID userId, int page, int size) {
//
//        User user = getUser(userId);
//
//        Pageable pageable = PageRequest.of(page, size);
//
//        return orderRepository
//                .findByUserOrderByCreatedAtDesc(user, pageable)
//                .map(this::mapToResponse);
//    }
//
//    @Override
//    public OrderResponse getOrderById(UUID userId, Long orderId) {
//
//        User user = getUser(userId);
//
//        Order order = orderRepository.findById(orderId)
//                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
//
//        if (!order.getUser().getId().equals(user.getId())) {
//            throw new UnauthorizedException("Unauthorized access");
//        }
//
//        return mapToResponse(order);
//    }
//
//    private User getUser(UUID userId) {
//        return userRepository.findById(userId)
//                .orElseThrow(() -> new BadRequestException("User not found"));
//    }
//
//    private String generateOrderNumber() {
//        return "ORD-" + System.currentTimeMillis();
//    }
//
//    private void mapAddressSnapshot(Order order, Address address) {
//        order.setDeliveryFullName(address.getFullName());
//        order.setDeliveryPhone(address.getPhoneNumber());
//        order.setDeliveryStreet(address.getStreet());
//        order.setDeliveryCity(address.getCity());
//        order.setDeliveryState(address.getState());
//        order.setDeliveryPinCode(address.getPinCode());
//        order.setDeliveryCountry(address.getCountry());
//    }
//
//    private OrderResponse mapToResponse(Order o) {
//
//        List<OrderItemResponse> items = o.getOrderItems().stream()
//                .map(i -> OrderItemResponse.builder()
//                        .menuItemId(i.getMenuItem().getId())
//                        .name(i.getMenuItem().getName())
//                        .imageUrl(i.getMenuItem().getImageUrl())
//                        .isVeg(i.getMenuItem().isVeg())
//                        .price(i.getPriceAtTime())
//                        .quantity(i.getQuantity())
//                        .subtotal(i.getSubtotal())
//                        .build()
//                )
//                .toList();
//
//        DeliveryAddressResponse address = DeliveryAddressResponse.builder()
//                .fullName(o.getDeliveryFullName())
//                .phone(o.getDeliveryPhone())
//                .street(o.getDeliveryStreet())
//                .city(o.getDeliveryCity())
//                .state(o.getDeliveryState())
//                .pinCode(o.getDeliveryPinCode())
//                .country(o.getDeliveryCountry())
//                .build();
//
//        List<ReviewResponse> reviews = reviewRepository.findByOrder(o)
//                .stream()
//                .map(r -> ReviewResponse.builder()
//                        .menuItemId(r.getMenuItem().getId())
//                        .userName(
//                                userRepository.findById(r.getUserId())
//                                        .map(User::getUsername)
//                                        .orElse("User")
//                        )
//                        .rating(r.getRating())
//                        .comment(r.getComment())
//                        .createdAt(r.getCreatedAt())
//                        .build())
//                .toList();
//
//        return OrderResponse.builder()
//                .orderId(o.getId())
//                .orderNumber(o.getOrderNumber())
//                .status(o.getStatus())
//                .paymentMethod(o.getPaymentMethod())
//                .paymentStatus(o.getPaymentStatus())
//                .totalAmount(o.getTotalAmount())
//                .discountAmount(o.getDiscountAmount())
//                .deliveryFee(o.getDeliveryFee())
//                .finalAmount(o.getFinalAmount())
//                .placedAt(o.getPlacedAt())
//                .deliveryAddress(address)
//                .items(items)
//                .reviews(reviews)
//                .build();
//    }
//}
