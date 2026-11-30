package com.parihara.parihara.service;

import com.parihara.parihara.dto.AuthRequestDTO;
import com.parihara.parihara.dto.AuthResponseDTO;
import com.parihara.parihara.dto.ChangePasswordDTO;
import com.parihara.parihara.dto.OfficerCreateRequestDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.UserProfileUpdateDTO;
import com.parihara.parihara.dto.UserRequestDTO;
import com.parihara.parihara.dto.UserResponseDTO;
import com.parihara.parihara.enums.UserRole;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface UserService {
    PaginatedResponse<UserResponseDTO> getAllUsers(Pageable pageable);

    UserResponseDTO getUserById(UUID id);

    void deleteUser(UUID id);

    UserResponseDTO addUser(UserRequestDTO userRequestDTO);

    UserResponseDTO createOfficer(OfficerCreateRequestDTO request);

    UserResponseDTO updateUserRole(UUID userId, UserRole role);

    UserResponseDTO updateUserStatus(UUID userId, boolean enabled);

    UserResponseDTO updateProfile(UUID userId, UserProfileUpdateDTO dto);

    UserResponseDTO updateAvatar(UUID userId, MultipartFile image);

    void changePassword(UUID userId, ChangePasswordDTO dto);

    AuthResponseDTO authenticate(AuthRequestDTO authRequestDTO);

    AuthResponseDTO refreshToken(String refreshToken);

    void logout(String refreshToken);

    void logoutAll(UUID userId);
}
