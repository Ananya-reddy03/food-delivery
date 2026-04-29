package com.foodapp.backend.controller;


import com.foodapp.backend.dtos.RiderLocationRequest;
import com.foodapp.backend.security.CustomUserPrincipal;
import com.foodapp.backend.service.RiderTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rider")
@RequiredArgsConstructor
public class RiderController {

    private final RiderTrackingService servcie;

    @PatchMapping("/location")
    public String updateLocation(@AuthenticationPrincipal CustomUserPrincipal principal,
                                 @RequestBody RiderLocationRequest riderLocationRequest){
        servcie.updateLocation(principal.getUserId(),
                riderLocationRequest);

        return "Location of rider updated successfully";
    }
}
