package com.solarev.auth.controller;

import com.solarev.auth.model.CustomerProfile;
import com.solarev.auth.payload.request.CustomerProfileRequest;
import com.solarev.auth.payload.response.MessageResponse;
import com.solarev.auth.security.services.CustomerProfileService;
import com.solarev.auth.security.services.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/customer")
public class CustomerProfileController {
    private static final Logger logger = LoggerFactory.getLogger(CustomerProfileController.class);

    @Autowired
    private CustomerProfileService customerProfileService;

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        logger.info("Accessing profile. Authentication: {}",
                authentication != null ? authentication.getName() : "NULL");

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        Optional<CustomerProfile> profile = customerProfileService.getProfileByUserId(userDetails.getId());

        if (profile.isPresent()) {
            return ResponseEntity.ok(profile.get());
        } else {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Profile not found!"));
        }
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> getProfileByUserId(@PathVariable Long userId) {
        Optional<CustomerProfile> profile = customerProfileService.getProfileByUserId(userId);

        if (profile.isPresent()) {
            return ResponseEntity.ok(profile.get());
        } else {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: Profile not found for User ID: " + userId));
        }
    }

    @PostMapping("/profile")
    public ResponseEntity<?> createOrUpdateProfile(@RequestBody CustomerProfileRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        try {
            customerProfileService.createOrUpdateProfile(userDetails.getId(), request);
            return ResponseEntity.ok(new MessageResponse("Profile updated successfully!"));
        } catch (Exception e) {
            logger.error("Error updating profile: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(new MessageResponse("Error: " + e.getMessage()));
        }
    }
}
