package com.solarev.auth.controller;

import com.solarev.auth.model.Role;
import com.solarev.auth.model.User;

import com.solarev.auth.payload.request.LoginRequest;

import com.solarev.auth.payload.request.SignupRequest;
import com.solarev.auth.payload.response.JwtResponse;
import com.solarev.auth.payload.response.MessageResponse;
import com.solarev.auth.payload.response.SignupResponse;
import com.solarev.auth.repository.UserRepository;
import com.solarev.auth.security.jwt.JwtUtils;
import com.solarev.auth.security.services.UserDetailsImpl;
import com.solarev.auth.repository.CustomerProfileRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Random;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final Map<String, String> otpCache = new ConcurrentHashMap<>();
    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    CustomerProfileRepository customerProfileRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/generate-otp")
    public ResponseEntity<?> generateOtp(@RequestBody Map<String, String> request) {
        String mobileNumber = request.get("mobileNumber");
        if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Mobile number is required."));
        }

        // Simulating 6 digit random OTP
        String otp = String.format("%06d", new Random().nextInt(999999));
        otpCache.put(mobileNumber, otp);

        System.out.println("==========================================");
        System.out.println("OTP FOR " + mobileNumber + " IS: " + otp);
        System.out.println("==========================================");

        return ResponseEntity.ok(new MessageResponse("OTP sent successfully."));
    }

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        if (loginRequest.getMobileNumber() != null && loginRequest.getOtp() != null) {
            // OTP login flow
            String cachedOtp = otpCache.get(loginRequest.getMobileNumber());
            if (cachedOtp == null || !cachedOtp.equals(loginRequest.getOtp())) {
                return ResponseEntity.badRequest().body(new MessageResponse("Error: Invalid or expired OTP!"));
            }
            User user = userRepository.findByMobileNumber(loginRequest.getMobileNumber())
                    .orElseThrow(() -> new RuntimeException("Error: User not found with this mobile number."));

            UserDetailsImpl userDetails = UserDetailsImpl.build(user);
            Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null,
                    userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);

            otpCache.remove(loginRequest.getMobileNumber());

            return ResponseEntity.ok(new JwtResponse(jwt,
                    userDetails.getId(),
                    userDetails.getEmail(),
                    userDetails.getUserName(),
                    userDetails.getAuthorities().iterator().next().getAuthority()));
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String role = userDetails.getAuthorities().iterator().next().getAuthority();

        return ResponseEntity.ok(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getEmail(),
                userDetails.getUserName(),
                role));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        String strRole = signUpRequest.getRole() == null ? "CUSTOMER" : signUpRequest.getRole().toUpperCase();

        if ("CUSTOMER".equals(strRole)) {
            // OTP Validation for Customer
            String cachedOtp = otpCache.get(signUpRequest.getMobileNumber());
            if (cachedOtp == null || !cachedOtp.equals(signUpRequest.getOtp())) {
                return ResponseEntity.badRequest().body(new MessageResponse("Error: Invalid or expired OTP!"));
            }
            if (userRepository.existsByMobileNumber(signUpRequest.getMobileNumber())) {
                return ResponseEntity.badRequest().body(new MessageResponse("Error: Mobile number is already in use!"));
            }
            if (signUpRequest.getEmail() != null && userRepository.existsByEmail(signUpRequest.getEmail())) {
                return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
            }

            User user = new User();
            user.setMobileNumber(signUpRequest.getMobileNumber());
            user.setEmail(signUpRequest.getEmail());
            // Random secure password since they login with OTP
            user.setPassword(encoder.encode(UUID.randomUUID().toString()));
            user.setUserName(signUpRequest.getUserName());
            user.setRole(Role.ROLE_CUSTOMER);
            userRepository.save(user);

            // Automatically create Customer Profile during registration
            com.solarev.auth.model.CustomerProfile profile = new com.solarev.auth.model.CustomerProfile();
            profile.setUser(user);
            profile.setName(signUpRequest.getUserName());
            profile.setLocation(signUpRequest.getLocation());
            profile.setElectricityConsumption(signUpRequest.getElectricityConsumption());
            profile.setRoofType(signUpRequest.getRoofType());
            profile.setBudget(signUpRequest.getBudget());

            customerProfileRepository.save(profile);

            otpCache.remove(signUpRequest.getMobileNumber());
            return ResponseEntity.ok(new SignupResponse("User registered successfully!", user.getId()));
        }

        // Email & Password Validation for Admin/Installer
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Email is already in use!"));
        }

        // Create new user's account
        User user = new User();
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(encoder.encode(signUpRequest.getPassword()));
        user.setUserName(signUpRequest.getUserName());

        Role role;

        switch (strRole) {
            case "SUPER_ADMIN":
                role = Role.ROLE_SUPER_ADMIN;
                break;
            case "INSTALLER":
                role = Role.ROLE_INSTALLER;
                break;
            default:
                role = Role.ROLE_CUSTOMER;
        }

        user.setRole(role);
        userRepository.save(user);

        return ResponseEntity.ok(new SignupResponse("User registered successfully!", user.getId()));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody String email) {
        // For local simulation, we just check if user exists and return a mock token
        if (userRepository.existsByEmail(email)) {
            String mockToken = UUID.randomUUID().toString();
            System.out.println("DEBUG: Password reset token for " + email + ": " + mockToken);
            return ResponseEntity
                    .ok(new MessageResponse("Password reset link sent to your email (simulated). Check console."));
        }
        return ResponseEntity.badRequest().body(new MessageResponse("Error: Email not found."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody String newPassword) {
        // Simplification: In a real app, you'd verify the token first
        return ResponseEntity.ok(new MessageResponse("Password has been reset successfully."));
    }
}
