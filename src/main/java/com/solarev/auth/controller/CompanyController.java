package com.solarev.auth.controller;

import com.solarev.auth.model.Company;
import com.solarev.auth.repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/company")
public class CompanyController {

    @Autowired
    CompanyRepository companyRepository;

    @PostMapping("/register")
    public ResponseEntity<?> registerCompany(@RequestBody Company company) {
        try {
            // Find existing company by userId to perform an update if ID is missing
            if (company.getId() == null && company.getUserId() != null) {
                companyRepository.findByUserId(company.getUserId()).ifPresent(existing -> {
                    company.setId(existing.getId());
                    // Keep existing approval status if not provided
                    if (company.getApprovalStatus() == null) {
                        company.setApprovalStatus(existing.getApprovalStatus());
                        company.setApproved(existing.isApproved());
                    }
                });
            }
            Company savedCompany = companyRepository.save(company);
            return ResponseEntity.ok(savedCompany);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: Could not save company details.");
        }
    }

    @GetMapping("/stats/{userId}")
    public ResponseEntity<?> getCompanyStats(@PathVariable Long userId) {
        return companyRepository.findByUserId(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllCompanies() {
        return ResponseEntity.ok(companyRepository.findAll());
    }

    @GetMapping("/approved")
    public ResponseEntity<List<Company>> getAllApprovedCompanies() {
        return ResponseEntity.ok(companyRepository.findByIsApproved(true));
    }

    @PutMapping("/status/{id}")
    public ResponseEntity<?> updateCompanyStatus(@PathVariable Long id, @RequestParam String status) {
        return companyRepository.findById(id).map(company -> {
            company.setApprovalStatus(status);
            company.setApproved("APPROVED".equalsIgnoreCase(status));
            companyRepository.save(company);
            return ResponseEntity.ok("Status updated successfully");
        }).orElse(ResponseEntity.notFound().build());
    }
}
