package com.northhaul.service;

import com.northhaul.dto.request.CreateStaffRequest;
import com.northhaul.entity.User;
import com.northhaul.enums.UserRole;
import com.northhaul.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<User> getAllStaff() {
        // Return all users who are OPERATIONS or DISPATCHER
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == UserRole.OPERATIONS || u.getRole() == UserRole.DISPATCHER || u.getRole() == UserRole.MANAGER)
                .toList();
    }

    @Transactional
    public User createStaff(CreateStaffRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .active(true)
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public void deactivateStaff(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        // Prevent deactivating oneself or other managers if needed, but for now just deactivate
        user.setActive(false);
        userRepository.save(user);
    }
}
