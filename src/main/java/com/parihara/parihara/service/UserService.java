package com.parihara.parihara.service;

import com.parihara.parihara.dto.AuthRequestDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.UserRequestDTO;
import com.parihara.parihara.dto.UserResponseDTO;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public interface UserService {
    PaginatedResponse<UserResponseDTO> getAllUsers(Pageable pageable);

    UserResponseDTO getUserById(UUID id);

    void deleteUser(UUID id);

    String addUser(UserRequestDTO userRequestDTO);

    String authenticate(AuthRequestDTO authRequestDTO);

}
