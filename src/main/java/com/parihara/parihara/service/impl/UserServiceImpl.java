package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.AuthRequestDTO;
import com.parihara.parihara.dto.AuthResponseDTO;
import com.parihara.parihara.dto.ChangePasswordDTO;
import com.parihara.parihara.dto.OfficerCreateRequestDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.UserProfileUpdateDTO;
import com.parihara.parihara.dto.UserRequestDTO;
import com.parihara.parihara.dto.UserResponseDTO;
import com.parihara.parihara.enums.UserRole;
import com.parihara.parihara.exceptions.UserExceptions;
import com.parihara.parihara.mapper.UserMapper;
import com.parihara.parihara.model.Department;
import com.parihara.parihara.model.Users;
import com.parihara.parihara.model.Ward;
import com.parihara.parihara.repository.DepartmentRepository;
import com.parihara.parihara.repository.UserRepository;
import com.parihara.parihara.repository.WardRepository;
import com.parihara.parihara.service.FileStorageService;
import com.parihara.parihara.service.RefreshTokenService;
import com.parihara.parihara.service.UserService;
import com.parihara.parihara.util.AppConstant;
import com.parihara.parihara.util.JWTUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repo;
    private final DepartmentRepository departmentRepository;
    private final WardRepository wardRepository;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final JWTUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final FileStorageService fileStorageService;

    @Override
    public PaginatedResponse<UserResponseDTO> getAllUsers(Pageable pageable) {
        Page<UserResponseDTO> page = repo.findAll(pageable)
                .map(userMapper::toDTO);
        return new PaginatedResponse<>(
                page.getContent(),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.hasPrevious()
        );
    }

    @Override
    public UserResponseDTO getUserById(UUID id) {
        Users user = repo.findById(id).orElseThrow(() -> new UserExceptions("User not found: " + id));
        return userMapper.toDTO(user);
    }

    @Override
    public void deleteUser(UUID id) {
        if (!repo.existsById(id)) {
            throw new UserExceptions("User not found: " + id);
        }
        repo.deleteById(id);
    }

    @Override
    public AuthResponseDTO authenticate(AuthRequestDTO authRequestDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequestDTO.getUserName(), authRequestDTO.getPassword())
        );
        if (!authentication.isAuthenticated()) {
            throw new BadCredentialsException(AppConstant.LOGINFAILED);
        }
        Users user = repo.findByUserName(authRequestDTO.getUserName());
        String token = jwtUtil.generateToken(user.getUserName(), user.getUserId());
        String refreshToken = refreshTokenService.createRefreshToken(user);
        return AuthResponseDTO.builder()
                .token(token)
                .refreshToken(refreshToken)
                .expiresInMs(jwtUtil.getExpirationMs())
                .refreshExpiresInMs(refreshTokenService.getRefreshExpirationMs())
                .user(userMapper.toDTO(user))
                .build();
    }

    @Override
    public AuthResponseDTO refreshToken(String refreshToken) {
        RefreshTokenService.RotationResult rotated = refreshTokenService.rotateRefreshToken(refreshToken);
        Users user = rotated.user();
        String newAccessToken = jwtUtil.generateToken(user.getUserName(), user.getUserId());
        return AuthResponseDTO.builder()
                .token(newAccessToken)
                .refreshToken(rotated.newRawRefreshToken())
                .expiresInMs(jwtUtil.getExpirationMs())
                .refreshExpiresInMs(refreshTokenService.getRefreshExpirationMs())
                .user(userMapper.toDTO(user))
                .build();
    }

    @Override
    public void logout(String refreshToken) {
        refreshTokenService.revokeToken(refreshToken);
    }

    @Override
    public void logoutAll(UUID userId) {
        refreshTokenService.revokeAllForUser(userId);
    }

    @Override
    public UserResponseDTO addUser(UserRequestDTO userRequestDTO) {
        if (repo.existsByPhoneNumber(userRequestDTO.getPhoneNumber())) {
            log.warn(AppConstant.USERALREADYEXIST);
            throw new UserExceptions(AppConstant.USERALREADYEXIST);
        }
        if (repo.existsByEmailId(userRequestDTO.getEmailId())) {
            throw new UserExceptions("User with this email already exists");
        }
        if (repo.existsByUserName(userRequestDTO.getUserName())) {
            throw new UserExceptions("Username already exists");
        }

        Users user = userMapper.toEntity(userRequestDTO);
        user.setPassword(passwordEncoder.encode(userRequestDTO.getPassword()));
        Users saved = repo.save(user);
        log.debug(AppConstant.ADDUSERSUCCESS);
        return userMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public UserResponseDTO createOfficer(OfficerCreateRequestDTO request) {
        if (repo.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new UserExceptions(AppConstant.USERALREADYEXIST);
        }
        if (repo.existsByEmailId(request.getEmailId())) {
            throw new UserExceptions("User with this email already exists");
        }
        if (repo.existsByUserName(request.getUserName())) {
            throw new UserExceptions("Username already exists");
        }

        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Department not found: " + request.getDepartmentId()));
        }

        Ward ward = null;
        if (request.getWardId() != null) {
            ward = wardRepository.findById(request.getWardId())
                    .orElseThrow(() -> new IllegalArgumentException("Ward not found: " + request.getWardId()));
        }

        Users officer = Users.builder()
                .userName(request.getUserName().trim())
                .phoneNumber(request.getPhoneNumber().trim())
                .emailId(request.getEmailId().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.OFFICER)
                .enabled(true)
                .department(department)
                .ward(ward)
                .build();

        return userMapper.toDTO(repo.save(officer));
    }

    @Override
    @Transactional
    public UserResponseDTO updateUserRole(UUID userId, UserRole role) {
        Users user = repo.findById(userId)
                .orElseThrow(() -> new UserExceptions("User not found: " + userId));
        user.setRole(role);
        return userMapper.toDTO(repo.save(user));
    }

    @Override
    @Transactional
    public UserResponseDTO updateUserStatus(UUID userId, boolean enabled) {
        Users user = repo.findById(userId)
                .orElseThrow(() -> new UserExceptions("User not found: " + userId));
        user.setEnabled(enabled);
        Users saved = repo.save(user);
        if (!enabled) {
            refreshTokenService.revokeAllForUser(userId);
        }
        return userMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public UserResponseDTO updateProfile(UUID userId, UserProfileUpdateDTO dto) {
        Users user = repo.findById(userId)
                .orElseThrow(() -> new UserExceptions("User not found: " + userId));

        if (dto.getUserName() != null && !dto.getUserName().isBlank()) {
            String trimmed = dto.getUserName().trim();
            if (!trimmed.equals(user.getUserName()) && repo.existsByUserName(trimmed)) {
                throw new UserExceptions("Username already exists");
            }
            user.setUserName(trimmed);
        }
        if (dto.getPhoneNumber() != null && !dto.getPhoneNumber().isBlank()) {
            String phone = dto.getPhoneNumber().trim();
            if (!phone.equals(user.getPhoneNumber()) && repo.existsByPhoneNumber(phone)) {
                throw new UserExceptions(AppConstant.USERALREADYEXIST);
            }
            user.setPhoneNumber(phone);
        }
        if (dto.getEmailId() != null && !dto.getEmailId().isBlank()) {
            String email = dto.getEmailId().trim();
            if (!email.equalsIgnoreCase(user.getEmailId()) && repo.existsByEmailId(email)) {
                throw new UserExceptions("User with this email already exists");
            }
            user.setEmailId(email);
        }

        return userMapper.toDTO(repo.save(user));
    }

    @Override
    @Transactional
    public UserResponseDTO updateAvatar(UUID userId, MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Avatar image file is required");
        }
        String contentType = image.getContentType();
        if (contentType != null && !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed");
        }

        Users user = repo.findById(userId)
                .orElseThrow(() -> new UserExceptions("User not found: " + userId));
        try {
            String url = fileStorageService.uploadFile(image);
            user.setProfileUrl(url);
            return userMapper.toDTO(repo.save(user));
        } catch (IOException e) {
            log.error("Failed to upload avatar for userId={}", userId, e);
            throw new UserExceptions("Failed to upload profile image", e);
        }
    }

    @Override
    @Transactional
    public void changePassword(UUID userId, ChangePasswordDTO dto) {
        Users user = repo.findById(userId)
                .orElseThrow(() -> new UserExceptions("User not found: " + userId));

        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new BadCredentialsException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        repo.save(user);
    }
}
