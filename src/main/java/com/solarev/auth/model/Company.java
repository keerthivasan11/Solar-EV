package com.solarev.auth.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "companies")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String companyName;
    private String ownerName;
    private String mobileNumber;
    private String email;
    private String gstNumber;
    private String address;
    private String serviceAreas;
    private Integer yearsOfExperience;
    private String servicesOffered;
    private String planType;
    private String approvalStatus = "PENDING"; // PENDING, APPROVED, REJECTED
    private boolean isApproved = false;

    // Dashboard metrics
    private Integer totalLeadsReceived = 0;
    private Integer profileClickCount = 0;
    private Integer activeLeads = 0;
    private Integer closedLeads = 0;

    @Column(name = "user_id")

    private Long userId;
}
