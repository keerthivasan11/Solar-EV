package com.solarev.auth.payload.request;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class LoginRequest {
    @Email
    private String email;

    private String password;

    private String mobileNumber;
    private String otp;
}
