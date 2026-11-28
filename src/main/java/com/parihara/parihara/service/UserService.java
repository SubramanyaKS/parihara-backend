package com.parihara.parihara.service;

import com.parihara.parihara.dto.AuthRequestDTO;
import com.parihara.parihara.dto.AuthResponseDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.UserRequestDTO;
import com.parihara.parihara.dto.UserResponseDTO;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UserService {
    PaginatedResponse<UserResponseDTO> getAllUsers(Pageable pageable);

    UserResponseDTO getUserById(UUID id);

    void deleteUser(UUID id);

    UserResponseDTO addUser(UserRequestDTO userRequestDTO);

    AuthResponseDTO authenticate(AuthRequestDTO authRequestDTO);

    AuthResponseDTO refreshToken(String refreshToken);

    void logout(String refreshToken);

    void logoutAll(UUID userId);
}
