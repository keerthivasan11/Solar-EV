package com.solarev.auth.payload.request;

import lombok.Data;

@Data
public class CustomerProfileRequest {
    private String name;
    private String location;
    private String electricityConsumption;
    private String roofType;
    private String budget;
}
