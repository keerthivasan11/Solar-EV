package com.solarev.auth.config;

import com.solarev.auth.model.Role;
import com.solarev.auth.model.User;
import com.solarev.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {

        System.out.println("🔎 Checking Super Admin availability...");

        Optional<User> superAdmin = userRepository.findByRole(Role.ROLE_SUPER_ADMIN);

        if (superAdmin.isPresent()) {

            User admin = superAdmin.get();

            System.out.println("✅ Super Admin already exists");
            System.out.println("Admin Email : " + admin.getEmail());
            System.out.println("Admin Name  : " + admin.getUserName());
            System.out.println("Admin Role  : " + admin.getRole());

        } else {

            System.out.println("⚠️ No Super Admin found in database.");
            System.out.println("⚠️ Please create Super Admin using Register API.");
        }
    }
}
