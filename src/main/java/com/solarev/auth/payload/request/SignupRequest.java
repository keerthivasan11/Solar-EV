package com.solarev.auth.payload.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class SignupRequest {
    @Size(max = 50)
    @Email
    private String email;

    @NotBlank
    private String role;

    @Size(min = 6, max = 40)
    private String password;

    private String mobileNumber;
    private String otp;

    @NotBlank
    private String userName;

    private String location;
    private String electricityConsumption;
    private String roofType;
    private String budget;
}
