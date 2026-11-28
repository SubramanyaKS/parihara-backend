package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.AuthRequestDTO;
import com.parihara.parihara.dto.AuthResponseDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.UserRequestDTO;
import com.parihara.parihara.dto.UserResponseDTO;
import com.parihara.parihara.exceptions.UserExceptions;
import com.parihara.parihara.mapper.UserMapper;
import com.parihara.parihara.model.Users;
import com.parihara.parihara.repository.UserRepository;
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

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repo;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final JWTUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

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
}
