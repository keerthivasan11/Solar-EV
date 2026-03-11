package com.solarev.auth.repository;

import com.solarev.auth.model.Role;
import com.solarev.auth.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    Optional<User> findByMobileNumber(String mobileNumber);

    Boolean existsByEmail(String email);

    Boolean existsByMobileNumber(String mobileNumber);

    Optional<User> findByRole(Role role);

}
