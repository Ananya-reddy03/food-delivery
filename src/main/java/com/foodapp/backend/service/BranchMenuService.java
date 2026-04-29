package com.foodapp.backend.service;


import com.foodapp.backend.dtos.BranchMenuRequest;
import com.foodapp.backend.dtos.BranchMenuResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface BranchMenuService {

    BranchMenuResponse addToBranch(
            UUID adminId,
            BranchMenuRequest request
    );

    BranchMenuResponse updatePrice(
            UUID adminId,
            Long branchMenuId,
            BigDecimal price
    );

    BranchMenuResponse updateStock(
            UUID adminId,
            Long branchMenuId,
            Integer stock
    );

    BranchMenuResponse updateAvailability(
            UUID adminId,
            Long branchMenuId,
            boolean available
    );

    List<BranchMenuResponse> getMyBranchMenu(UUID adminId);

    List<BranchMenuResponse> getPublicBranchMenu(Long restaurantId);
}