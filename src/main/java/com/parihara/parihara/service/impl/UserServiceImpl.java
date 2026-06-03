package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.AuthRequestDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.UserRequestDTO;
import com.parihara.parihara.dto.UserResponseDTO;
import com.parihara.parihara.exceptions.UserExceptions;
import com.parihara.parihara.mapper.UserMapper;
import com.parihara.parihara.model.Users;
import com.parihara.parihara.repository.UserRepository;
import com.parihara.parihara.service.UserService;
import com.parihara.parihara.util.AppConstant;
import com.parihara.parihara.util.JWTUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.jaxb.SpringDataJaxb.PageRequestDto;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repo;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;
    private final JWTUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PaginatedResponse<UserResponseDTO> getAllUsers(Pageable pageable) {
        Page<UserResponseDTO> page=repo.findAll(pageable)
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
        Users user = repo.findById(id).orElseThrow(() -> new UserExceptions("User not found " + id));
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
    public String authenticate(AuthRequestDTO authRequestDTO) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authRequestDTO.getUserName(), authRequestDTO.getPassword()));
        if (authentication.isAuthenticated()) {
            Users user = repo.findByUserName(authRequestDTO.getUserName());
            return jwtUtil.generateToken(authRequestDTO.getUserName(), user.getUserId());
        } else {
            return AppConstant.LOGINFAILED;
        }
    }

    @Override
    public String addUser(UserRequestDTO userRequestDTO) {
        try {
            Users user1 = repo.findByPhoneNumber(userRequestDTO.getPhoneNumber());
            if (user1 != null) {
                log.error(AppConstant.USERALREADYEXIST);
                throw new UserExceptions(AppConstant.USERALREADYEXIST);
            }
            Users user = userMapper.toEntity(userRequestDTO);
            user.setPassword(passwordEncoder.encode(userRequestDTO.getPassword()));
            repo.save(user);
            log.debug(AppConstant.ADDUSERSUCCESS);
            return AppConstant.ADDUSERSUCCESS;

        } catch (Exception e) {
            log.error(String.valueOf(e));
            throw new UserExceptions("Something went wrong", e);
        }
    }
}
