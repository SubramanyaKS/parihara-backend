package com.parihara.parihara.service;

import com.parihara.parihara.dto.AuthRequestDTO;
import com.parihara.parihara.dto.UserRequestDTO;
import com.parihara.parihara.dto.UserResponseDTO;
import com.parihara.parihara.model.Users;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public interface UserService {
    List<UserResponseDTO> getAllUsers();

    UserResponseDTO getUserById(UUID id);

    void deleteUser(UUID id);

    String addUser(UserRequestDTO userRequestDTO);

    String authenticate(AuthRequestDTO authRequestDTO);

}
