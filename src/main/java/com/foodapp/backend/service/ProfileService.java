package com.foodapp.backend.service;

import com.foodapp.backend.dtos.ProfileResponse;

import java.util.UUID;

public interface ProfileService {

    ProfileResponse getProfile(UUID userId);
}
