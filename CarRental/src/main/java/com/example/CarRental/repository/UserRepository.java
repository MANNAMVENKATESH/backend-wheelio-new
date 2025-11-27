package com.example.CarRental.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.CarRental.entity.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
    User findByEmail(String email);
    Optional<User> findByResetToken(String resetToken);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}
