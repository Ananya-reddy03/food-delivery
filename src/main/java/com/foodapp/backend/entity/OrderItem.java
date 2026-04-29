package com.foodapp.backend.entity;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer quantity;

    //  PRICE SNAPSHOT (CRITICAL)
    private BigDecimal priceAtTime;

    private BigDecimal subtotal;

    // 🔗 Many OrderItems → One Order
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // 🔗 Many OrderItems → One MenuItem
    @ManyToOne
    @JoinColumn(name = "menu_item_id", nullable = false)
    private MenuItem menuItem;
}