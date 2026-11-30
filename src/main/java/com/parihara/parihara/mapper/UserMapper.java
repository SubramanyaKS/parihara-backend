package com.parihara.parihara.mapper;

import com.parihara.parihara.dto.UserRequestDTO;
import com.parihara.parihara.dto.UserResponseDTO;
import com.parihara.parihara.model.Users;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserMapper {
    public Users toEntity(UserRequestDTO dto) {
        if (dto == null) {
            throw new NullPointerException("User DTO is NULL");
        }
        Users user = new Users();
        user.setUserName(dto.getUserName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setRole(com.parihara.parihara.enums.UserRole.USER);
        user.setEmailId(dto.getEmailId());
        return user;
    }

    public UserResponseDTO toDTO(Users users) {
        if (users == null) {
            throw new NullPointerException("User is NULL");
        }
        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setUserId(users.getUserId());
        userResponseDTO.setUserName(users.getUserName());
        userResponseDTO.setPhoneNumber(users.getPhoneNumber());
        userResponseDTO.setEmailId(users.getEmailId());
        userResponseDTO.setProfileUrl(users.getProfileUrl());
        userResponseDTO.setRole(users.getRole());
        userResponseDTO.setEnabled(users.isEnabled());
        if (users.getDepartment() != null) {
            userResponseDTO.setDepartmentId(users.getDepartment().getId());
            userResponseDTO.setDepartmentName(users.getDepartment().getName());
        }
        if (users.getWard() != null) {
            userResponseDTO.setWardId(users.getWard().getId());
            userResponseDTO.setWardName(users.getWard().getName());
        }
        return userResponseDTO;

    }
}
