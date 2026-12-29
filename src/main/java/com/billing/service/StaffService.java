package com.billing.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.billing.dto.StaffDto;
import com.billing.entity.User;
import com.billing.enums.Role;
import com.billing.exception.BusinessException;
import com.billing.repository.UserRepository;

@Service
public class StaffService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllStaff() {
        return userRepository.findByRole(Role.STAFF);
    }

    public User createStaff(StaffDto dto) {

        if (dto.getFullName() == null || dto.getFullName().isBlank()) {
            throw new BusinessException("Full name is required");
        }

        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new BusinessException("Email is required");
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BusinessException("Email already exists");
        }

        if (dto.getPassword() == null || dto.getPassword().length() < 8) {
            throw new BusinessException("Password must contain at least 8 characters");
        }

        User user = new User();

        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(Role.STAFF);
        user.setActive(true);

        return userRepository.save(user);
    }
}