package com.solarev.auth.security.services;

import com.solarev.auth.model.CustomerProfile;
import com.solarev.auth.model.User;
import com.solarev.auth.payload.request.CustomerProfileRequest;
import com.solarev.auth.repository.CustomerProfileRepository;
import com.solarev.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CustomerProfileServiceImpl implements CustomerProfileService {

    @Autowired
    private CustomerProfileRepository customerProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Optional<CustomerProfile> getProfileByUserId(Long userId) {
        return customerProfileRepository.findByUserId(userId);
    }

    @Override
    @Transactional
    public CustomerProfile createOrUpdateProfile(Long userId, CustomerProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found with id: " + userId));

        CustomerProfile profile = customerProfileRepository.findByUserId(userId)
                .orElse(new CustomerProfile());

        profile.setUser(user);
        profile.setName(request.getName());
        profile.setLocation(request.getLocation());
        profile.setElectricityConsumption(request.getElectricityConsumption());
        profile.setRoofType(request.getRoofType());
        profile.setBudget(request.getBudget());

        return customerProfileRepository.save(profile);
    }
}
