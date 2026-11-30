package com.biosign.service.impl;

import java.time.LocalDateTime;
import com.biosign.security.jwt.*;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.biosign.dto.LoginRequestDTO;
import com.biosign.dto.LoginResponseDTO;
import com.biosign.dto.UserRequestDTO;
import com.biosign.dto.UserResponseDTO;
import com.biosign.entity.User;
import com.biosign.exception.DuplicateEmailException;
import com.biosign.exception.DuplicateGovernmentIdException;
import com.biosign.exception.DuplicatePhoneException;
import com.biosign.exception.InvalidCredentialsException;
import com.biosign.exception.UserNotFoundException;
import com.biosign.repository.UserRepository;
import com.biosign.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public UserResponseDTO registerUser(UserRequestDTO requestDTO) {

        // Check Email
        if (userRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateEmailException("Email already exists");
        }

        // Check Phone
        if (userRepository.existsByPhone(requestDTO.getPhone())) {
            throw new DuplicatePhoneException("Phone already exists");
        }

        // Check Government ID
        if (userRepository.existsByGovernmentIdNumber(requestDTO.getGovernmentIdNumber())) {
            throw new DuplicateGovernmentIdException("Government ID already exists");
        }

        User user = new User();

        user.setFullName(requestDTO.getFullName());
        user.setEmail(requestDTO.getEmail());
        user.setPhone(requestDTO.getPhone());

        // Encrypt Password using BCrypt
        user.setPassword(passwordEncoder.encode(requestDTO.getPassword()));

        user.setGovernmentIdNumber(requestDTO.getGovernmentIdNumber());

        user.setRole("USER");
        user.setStatus("ACTIVE");

        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        UserResponseDTO response = new UserResponseDTO();

        response.setId(savedUser.getId());
        response.setFullName(savedUser.getFullName());
        response.setEmail(savedUser.getEmail());
        response.setPhone(savedUser.getPhone());
        response.setGovernmentIdNumber(savedUser.getGovernmentIdNumber());
        response.setRole(savedUser.getRole());
        response.setStatus(savedUser.getStatus());

        return response;
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO requestDTO) {

        User user = userRepository.findByEmail(requestDTO.getEmail())
                .orElseThrow(() ->
                        new InvalidCredentialsException("Invalid Email or Password"));

        if (!passwordEncoder.matches(requestDTO.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid Email or Password");
        }

        // Generate JWT Token
        String token = jwtUtil.generateToken(user.getEmail());

        LoginResponseDTO response = new LoginResponseDTO();

        response.setId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setToken(token);
        response.setMessage("Login Successful");

        return response;
    }

    @Override
    public UserResponseDTO getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        UserResponseDTO response = new UserResponseDTO();

        response.setId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setGovernmentIdNumber(user.getGovernmentIdNumber());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());

        return response;
    }

    @Override
    public List<UserResponseDTO> getAllUsers() {

        List<User> users = userRepository.findAll();

        List<UserResponseDTO> responseList = new ArrayList<>();

        for (User user : users) {

            UserResponseDTO response = new UserResponseDTO();

            response.setId(user.getId());
            response.setFullName(user.getFullName());
            response.setEmail(user.getEmail());
            response.setPhone(user.getPhone());
            response.setGovernmentIdNumber(user.getGovernmentIdNumber());
            response.setRole(user.getRole());
            response.setStatus(user.getStatus());

            responseList.add(response);
        }

        return responseList;
    }

    @Override
    public UserResponseDTO updateUser(Long id, UserRequestDTO requestDTO) {

        throw new UnsupportedOperationException("Update will be implemented later");
    }

    @Override
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        userRepository.delete(user);
    }
}