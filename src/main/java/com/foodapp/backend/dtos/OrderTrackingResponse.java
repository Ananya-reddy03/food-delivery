package com.foodapp.backend.dtos;


import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderTrackingResponse {
    private Long orderId;
    private String status;
    private Double latitude;
    private Double longitude;
    private String riderName;
}
