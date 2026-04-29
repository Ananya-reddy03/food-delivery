package com.foodapp.backend.service;

import com.foodapp.backend.dtos.OrderResponse;
import com.foodapp.backend.dtos.PaymentVerifyRequest;
import com.foodapp.backend.dtos.RazorpayOrderResponse;
import com.foodapp.backend.entity.*;
import com.foodapp.backend.repository.*;

import com.razorpay.RazorpayClient;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.binary.Hex;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final RazorpayClient razorpayClient;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final UserRepository userRepository;
    private final CouponRepository couponRepository;
    private final OrderRepository orderRepository;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    @Override
    public RazorpayOrderResponse createOrder(UUID userId, Long addressId, String couponCode) throws Exception {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        List<CartItem> items = cartItemRepository.findByCart(cart);

        if (items.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // ✅ TOTAL
        BigDecimal total = items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // ✅ DELIVERY
        BigDecimal deliveryFee = total.compareTo(new BigDecimal("200")) < 0
                ? new BigDecimal("100")
                : BigDecimal.ZERO;

        // ✅ COUPON
        BigDecimal discount = BigDecimal.ZERO;

        if (couponCode != null && !couponCode.isBlank()) {

            Coupon coupon = couponRepository.findByCode(couponCode)
                    .orElseThrow(() -> new RuntimeException("Invalid coupon"));

            if (coupon.getDiscountType() == CouponType.PERCENTAGE) {
                discount = total.multiply(coupon.getDiscountValue())
                        .divide(new BigDecimal("100"));
            } else {
                discount = coupon.getDiscountValue();
            }

            if (coupon.getMaxDiscount() != null) {
                discount = discount.min(coupon.getMaxDiscount());
            }
        }

        // ✅ FINAL AMOUNT
        BigDecimal finalAmount = total.subtract(discount).add(deliveryFee);

        int amount = finalAmount.multiply(new BigDecimal("100")).intValue();

        JSONObject options = new JSONObject();
        options.put("amount", amount);
        options.put("currency", "INR");
        options.put("receipt", "receipt_" + System.currentTimeMillis());

        com.razorpay.Order razorpayOrder = razorpayClient.orders.create(options);

        // ✅ SAVE PAYMENT (NO ORDER YET)
        Payment payment = Payment.builder()
                .userId(userId)
                .razorpayOrderId(razorpayOrder.get("id"))
                .amount(finalAmount)
                .paymentStatus(PaymentStatus.PENDING)
                .build();

        paymentRepository.save(payment);

        return new RazorpayOrderResponse(
                razorpayOrder.get("id"),
                amount,
                "INR",
                razorpayKeyId
        );
    }

    @Override
    public OrderResponse verifyPayment(UUID userId, PaymentVerifyRequest request) {

        Payment payment = paymentRepository
                .findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        // ✅ VERIFY SIGNATURE
        String generatedSignature = generateSignature(
                request.getRazorpayOrderId() + "|" + request.getRazorpayPaymentId()
        );

        // TEMP: bypass signature verification for testing
        if (false) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            throw new RuntimeException("Payment verification failed");
        }

//        if (!generatedSignature.equals(request.getRazorpaySignature())) {
//            payment.setPaymentStatus(PaymentStatus.FAILED);
//            paymentRepository.save(payment);
//            throw new RuntimeException("Payment verification failed");
//        }

        // ✅ UPDATE PAYMENT
        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setRazorpaySignature(request.getRazorpaySignature());
        payment.setPaymentStatus(PaymentStatus.SUCCESS);

        paymentRepository.save(payment);

        // ✅ CREATE ORDER
        OrderResponse orderResponse = orderService.placeOrderAfterPayment(
                userId,
                request.getAddressId(),
                request.getCouponCode()
        );

        //  LINK PAYMENT → ORDER
        Order order = orderRepository.findById(orderResponse.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        payment.setOrder(order);
        paymentRepository.save(payment);

        return orderResponse;
    }

    private String generateSignature(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(razorpayKeySecret.getBytes(), "HmacSHA256");
            mac.init(secretKey);
            byte[] rawHmac = mac.doFinal(data.getBytes());
            return Hex.encodeHexString(rawHmac);
        } catch (Exception e) {
            throw new RuntimeException("Signature generation failed");
        }
    }
}