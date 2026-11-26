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
        userResponseDTO.setRole(users.getRole());
        return userResponseDTO;

    }
}
