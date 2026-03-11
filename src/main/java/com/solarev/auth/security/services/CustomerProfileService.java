package com.solarev.auth.security.services;

import com.solarev.auth.model.CustomerProfile;
import com.solarev.auth.payload.request.CustomerProfileRequest;
import java.util.Optional;

public interface CustomerProfileService {
    Optional<CustomerProfile> getProfileByUserId(Long userId);

    CustomerProfile createOrUpdateProfile(Long userId, CustomerProfileRequest request);
}
