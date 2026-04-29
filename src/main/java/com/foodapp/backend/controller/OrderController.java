package com.foodapp.backend.controller;

import com.foodapp.backend.dtos.*;
import com.foodapp.backend.entity.OrderStatus;
import com.foodapp.backend.security.CustomUserPrincipal;
import com.foodapp.backend.service.OrderService;
import com.foodapp.backend.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final PaymentService paymentService;

    // =====================================================
    // CUSTOMER FLOW
    // Place Order -> View Orders -> Cancel
    // =====================================================

    // COD Order
    @PostMapping("/cod")
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderResponse placeOrderCOD(
            @AuthenticationPrincipal CustomUserPrincipal user,
            @RequestBody PlaceOrderRequest request
    ) {
        return orderService.placeOrderCOD(
                user.getUserId(),
                request.getAddressId(),
                request.getCouponCode()
        );
    }

    // Online Payment Create Razorpay Order
    @PostMapping("/online/create-order")
    @PreAuthorize("hasRole('CUSTOMER')")
    public RazorpayOrderResponse createOnlineOrder(
            @AuthenticationPrincipal CustomUserPrincipal user,
            @RequestBody PlaceOrderRequest request
    ) throws Exception {

        return paymentService.createOrder(
                user.getUserId(),
                request.getAddressId(),
                request.getCouponCode()
        );
    }

    // Verify Payment + Final Place Order
    @PostMapping("/online/verify")
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderResponse verifyPayment(
            @AuthenticationPrincipal CustomUserPrincipal user,
            @RequestBody PaymentVerifyRequest request
    ) {
        return paymentService.verifyPayment(
                user.getUserId(),
                request
        );
    }

    // My Orders
    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public Page<OrderResponse> getMyOrders(
            @AuthenticationPrincipal CustomUserPrincipal user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return orderService.getUserOrders(
                user.getUserId(),
                page,
                size
        );
    }

    // Single Order
    @GetMapping("/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderResponse getMyOrder(
            @AuthenticationPrincipal CustomUserPrincipal user,
            @PathVariable Long orderId
    ) {
        return orderService.getOrderById(
                user.getUserId(),
                orderId
        );
    }

    // Cancel Order
    @PutMapping("/{orderId}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderResponse cancelOrder(
            @AuthenticationPrincipal CustomUserPrincipal user,
            @PathVariable Long orderId
    ) {
        return orderService.cancelOrder(
                user.getUserId(),
                orderId
        );
    }

    // =====================================================
    // ADMIN / RESTAURANT FLOW
    // Accept -> Prepare -> Ready -> Assign Rider
    // =====================================================

    // Restaurant Orders
    @GetMapping("/admin/restaurant/{restaurantId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<OrderResponse> getRestaurantOrders(
            @PathVariable Long restaurantId
    ) {
        return orderService.getRestaurantOrders(
                restaurantId
        );
    }

    // Update Status
    // CONFIRMED
    // PREPARING
    // READY_FOR_PICKUP
    @PutMapping("/admin/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse updateStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status
    ) {
        return orderService.updateOrderStatus(
                orderId,
                status
        );
    }

    // Auto Assign Nearest Rider
    @PutMapping("/admin/{orderId}/assign-rider")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse assignNearestRider(
            @PathVariable Long orderId
    ) {
        return orderService.autoAssignNearestRider(
                orderId
        );
    }

    // =====================================================
    // RIDER FLOW
    // Pickup -> Deliver -> History
    // =====================================================

    // Pickup Order
    @PutMapping("/rider/{orderId}/pickup")
    @PreAuthorize("hasRole('RIDER')")
    public OrderResponse pickupOrder(
            @AuthenticationPrincipal CustomUserPrincipal user,
            @PathVariable Long orderId
    ) {
        return orderService.pickupOrder(
                user.getUserId(),
                orderId
        );
    }

    // Deliver Order
    @PutMapping("/rider/{orderId}/deliver")
    @PreAuthorize("hasRole('RIDER')")
    public OrderResponse deliverOrder(
            @AuthenticationPrincipal CustomUserPrincipal user,
            @PathVariable Long orderId
    ) {
        return orderService.deliverOrder(
                user.getUserId(),
                orderId
        );
    }

    // Rider Order History
    @GetMapping("/rider/history")
    @PreAuthorize("hasRole('RIDER')")
    public List<OrderResponse> riderHistory(
            @AuthenticationPrincipal CustomUserPrincipal user
    ) {
        return orderService.getRiderOrders(
                user.getUserId()
        );
    }
}




//package com.foodapp.backend.controller;
//
//import com.foodapp.backend.dtos.*;
//import com.foodapp.backend.entity.OrderStatus;
//import com.foodapp.backend.security.CustomUserPrincipal;
//import com.foodapp.backend.service.OrderService;
//import com.foodapp.backend.service.PaymentService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Page;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/orders")
//@RequiredArgsConstructor
//public class OrderController {
//
//    private final OrderService orderService;
//    private final PaymentService paymentService;
//
//    // ==========================================
//    // CUSTOMER
//    // ==========================================
//
//    @PostMapping("/cod")
//    @PreAuthorize("hasRole('CUSTOMER')")
//    public OrderResponse placeOrderCOD(
//            @AuthenticationPrincipal CustomUserPrincipal user,
//            @RequestBody PlaceOrderRequest request
//    ) {
//        return orderService.placeOrderCOD(
//                user.getUserId(),
//                request.getAddressId(),
//                request.getCouponCode()
//        );
//    }
//
//    @PostMapping("/online/create-order")
//    @PreAuthorize("hasRole('CUSTOMER')")
//    public RazorpayOrderResponse createOrder(
//            @AuthenticationPrincipal CustomUserPrincipal user,
//            @RequestBody PlaceOrderRequest request
//    ) throws Exception {
//
//        return paymentService.createOrder(
//                user.getUserId(),
//                request.getAddressId(),
//                request.getCouponCode()
//        );
//    }
//
//    @PostMapping("/online/verify")
//    @PreAuthorize("hasRole('CUSTOMER')")
//    public OrderResponse verifyPayment(
//            @AuthenticationPrincipal CustomUserPrincipal user,
//            @RequestBody PaymentVerifyRequest request
//    ) {
//        return paymentService.verifyPayment(
//                user.getUserId(),
//                request
//        );
//    }
//
//    @GetMapping
//    @PreAuthorize("hasRole('CUSTOMER')")
//    public Page<OrderResponse> getMyOrders(
//            @AuthenticationPrincipal CustomUserPrincipal user,
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "5") int size
//    ) {
//        return orderService.getUserOrders(
//                user.getUserId(),
//                page,
//                size
//        );
//    }
//
//    @GetMapping("/{orderId}")
//    @PreAuthorize("hasRole('CUSTOMER')")
//    public OrderResponse getMyOrder(
//            @AuthenticationPrincipal CustomUserPrincipal user,
//            @PathVariable Long orderId
//    ) {
//        return orderService.getOrderById(
//                user.getUserId(),
//                orderId
//        );
//    }
//
//    @PutMapping("/{orderId}/cancel")
//    @PreAuthorize("hasRole('CUSTOMER')")
//    public OrderResponse cancelOrder(
//            @AuthenticationPrincipal CustomUserPrincipal user,
//            @PathVariable Long orderId
//    ) {
//        return orderService.cancelOrder(
//                user.getUserId(),
//                orderId
//        );
//    }
//
//    // ==========================================
//    // ADMIN
//    // ==========================================
//
//    @PutMapping("/admin/{orderId}/status")
//    @PreAuthorize("hasRole('ADMIN')")
//    public OrderResponse updateStatus(
//            @PathVariable Long orderId,
//            @RequestParam OrderStatus status
//    ) {
//        return orderService.updateOrderStatus(
//                orderId,
//                status
//        );
//    }
//
//    @GetMapping("/admin/restaurant/{restaurantId}")
//    @PreAuthorize("hasRole('ADMIN')")
//    public List<OrderResponse> getRestaurantOrders(
//            @PathVariable Long restaurantId
//    ) {
//        return orderService.getRestaurantOrders(
//                restaurantId
//        );
//    }
//
//    // ==========================================
//    // RIDER
//    // ==========================================
//
//    @PutMapping("/admin/{orderId}/assign-rider")
//    @PreAuthorize("hasRole('ADMIN')")
//    public OrderResponse assignNearestRider(
//            @PathVariable Long orderId
//    ) {
//        return orderService.autoAssignNearestRider(orderId);
//    }
//
//    @PutMapping("/rider/{orderId}/pickup")
//    @PreAuthorize("hasRole('RIDER')")
//    public OrderResponse pickupOrder(
//            @AuthenticationPrincipal CustomUserPrincipal user,
//            @PathVariable Long orderId
//    ) {
//        return orderService.pickupOrder(
//                user.getUserId(),
//                orderId
//        );
//    }
//
//    @PutMapping("/rider/{orderId}/deliver")
//    @PreAuthorize("hasRole('RIDER')")
//    public OrderResponse deliverOrder(
//            @AuthenticationPrincipal CustomUserPrincipal user,
//            @PathVariable Long orderId
//    ) {
//        return orderService.deliverOrder(
//                user.getUserId(),
//                orderId
//        );
//    }
//
//    @GetMapping("/rider/history")
//    @PreAuthorize("hasRole('RIDER')")
//    public List<OrderResponse> riderOrders(
//            @AuthenticationPrincipal CustomUserPrincipal user
//    ) {
//        return orderService.getRiderOrders(
//                user.getUserId()
//        );
//    }
//}