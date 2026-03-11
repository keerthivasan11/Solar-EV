package com.solarev.auth.security.services;

import com.solarev.auth.model.User;
import com.solarev.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    UserRepository userRepository;

    @Transactional
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        System.out.println("DEBUG: loadUserByUsername for identifier: [" + identifier + "]");
        User user;
        if (identifier != null && identifier.contains("@")) {
            user = userRepository.findByEmail(identifier)
                    .orElseThrow(() -> {
                        System.err.println("DEBUG: User not found with email: " + identifier);
                        return new UsernameNotFoundException("User Not Found with email: " + identifier);
                    });
        } else {
            user = userRepository.findByMobileNumber(identifier)
                    .orElseThrow(() -> {
                        System.err.println("DEBUG: User not found with mobile: " + identifier);
                        return new UsernameNotFoundException("User Not Found with mobile number: " + identifier);
                    });
        }
        System.out.println("DEBUG: User found: " + user.getUserName() + " (ID: " + user.getId() + ")");
        return UserDetailsImpl.build(user);
    }
}
