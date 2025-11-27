package com.example.CarRental.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.example.CarRental.entity.Payment;
import com.example.CarRental.entity.User;
import com.example.CarRental.repository.UserRepository;
import com.example.CarRental.repository.PaymentRepository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ServiceLayer {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PaymentRepository paymentRepo;
    
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User saveUser(User user) {
        // Check if email already exists
        if (userRepo.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        // Check if username already exists
        if (userRepo.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        // Hash password
        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        
        // Set default role if not provided
        if (user.getRole() == null) {
            user.setRole("CUSTOMER");
        }
        
        return userRepo.save(user);
    }

    public Payment savePayment(Payment payment) {
        // Set transaction ID if not provided
        if (payment.getTransactionId() == null) {
            payment.setTransactionId("TXN_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        return paymentRepo.save(payment);
    }

    public List<Payment> getPayments() {
        return paymentRepo.findAll();
    }

    public User authenticate(String username, String password) {
        User user = userRepo.findByUsername(username);
        if (user != null && user.getPassword() != null && passwordEncoder.matches(password, user.getPassword())) {
            return user;
        }
        throw new RuntimeException("Invalid credentials");
    }
    
    public User findByEmail(String email) {
        return userRepo.findByEmail(email);
    }
    
    public String generateResetToken(String email) {
        User user = userRepo.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("User not found with email: " + email);
        }
        
        String resetToken = UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(1)); // Token expires in 1 hour
        
        userRepo.save(user);
        
        // In a real application, you would send this token via email
        // For now, we'll return it (in production, this should be sent via email service)
        return resetToken;
    }
    
    public void resetPassword(String token, String newPassword) {
        Optional<User> userOpt = userRepo.findByResetToken(token);
        if (!userOpt.isPresent()) {
            throw new RuntimeException("Invalid reset token");
        }
        
        User user = userOpt.get();
        if (user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Reset token has expired");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        
        userRepo.save(user);
    }
    
    public User updateUserDetails(User user) {
        User existingUser = userRepo.findById(user.getId()).orElse(null);
        if (existingUser == null) {
            throw new RuntimeException("User not found");
        }
        
        // Update only non-null fields
        if (user.getFirstName() != null) existingUser.setFirstName(user.getFirstName());
        if (user.getLastName() != null) existingUser.setLastName(user.getLastName());
        if (user.getMobileNumber() != null) existingUser.setMobileNumber(user.getMobileNumber());
        if (user.getAddress() != null) existingUser.setAddress(user.getAddress());
        if (user.getCity() != null) existingUser.setCity(user.getCity());
        if (user.getState() != null) existingUser.setState(user.getState());
        if (user.getZipCode() != null) existingUser.setZipCode(user.getZipCode());
        if (user.getCountry() != null) existingUser.setCountry(user.getCountry());
        
        return userRepo.save(existingUser);
    }
}
