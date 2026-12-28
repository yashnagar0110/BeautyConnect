package com.beautyconnect.service;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.beautyconnect.dto.CreateUserRequest;
import com.beautyconnect.dto.UpdateUserRequest;
import com.beautyconnect.dto.UserResponse;
import com.beautyconnect.entities.Role;
import com.beautyconnect.entities.User;
import com.beautyconnect.exception.EmailAlreadyExistsException;
import com.beautyconnect.exception.ResourceNotFoundException;
import com.beautyconnect.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // CREATE USER
    public UserResponse createUser(CreateUserRequest request) {

        String email = request.getEmail()
                              .trim()
                              .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(
                "Email already registered"
            );
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(email);
        user.setPasswordHash(
            passwordEncoder.encode(request.getPassword())
        );
        user.setPhone(request.getPhone());
        user.setRole(Role.CUSTOMER);

        User savedUser = userRepository.save(user);

        return convertToResponse(savedUser);
    }

    // GET ALL USERS
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET USER BY ID
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "User not found with id: " + id
                    )
                );

        return convertToResponse(user);
    }

    // UPDATE USER
    public UserResponse updateUser(
            Long id, UpdateUserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "User not found with id: " + id
                    )
                );

        String email = request.getEmail()
                              .trim()
                              .toLowerCase(Locale.ROOT);

        if (!user.getEmail().equalsIgnoreCase(email)
                && userRepository.existsByEmail(email)) {

            throw new EmailAlreadyExistsException(
                "Email already registered"
            );
        }

        user.setName(request.getName());
        user.setEmail(email);
        user.setPhone(request.getPhone());

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
    }

    // DELETE USER
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "User not found with id: " + id
                    )
                );

        userRepository.delete(user);
    }

    // CONVERT ENTITY INTO RESPONSE DTO
    private UserResponse convertToResponse(User user) {

        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getPhone(),
            user.getRole(),
            user.getCreatedOn()
        );
    }
}
