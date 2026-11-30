package com.biosign.service;

import java.util.List;

import com.biosign.dto.LoginRequestDTO;
import com.biosign.dto.LoginResponseDTO;
import com.biosign.dto.UserRequestDTO;
import com.biosign.dto.UserResponseDTO;

public interface UserService {

    // User Registration
    UserResponseDTO registerUser(UserRequestDTO requestDTO);

    // User Login
    LoginResponseDTO login(LoginRequestDTO requestDTO);

    // Get User By ID
    UserResponseDTO getUserById(Long id);

    // Get All Users
    List<UserResponseDTO> getAllUsers();

    // Update User
    UserResponseDTO updateUser(Long id, UserRequestDTO requestDTO);

    // Delete User
    void deleteUser(Long id);

}