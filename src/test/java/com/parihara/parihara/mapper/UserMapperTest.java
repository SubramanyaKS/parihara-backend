package com.parihara.parihara.mapper;

import com.parihara.parihara.dto.UserRequestDTO;
import com.parihara.parihara.dto.UserResponseDTO;
import com.parihara.parihara.enums.UserRole;
import com.parihara.parihara.model.Users;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        userMapper = new UserMapper();
    }

    @Test
    void shouldMapAllFieldsFromRequestDtoToEntity() {
        UserRequestDTO userRequestDTO = new UserRequestDTO(
                null,
                "Mark",
                "9876543210",
                "mark@gmail.com",
                "Mark@123",
                UserRole.USER
        );

        Users users = userMapper.toEntity(userRequestDTO);
        assertNotNull(users);
        assertEquals(users.getUserName(), userRequestDTO.getUserName());
        assertEquals(users.getEmailId(), userRequestDTO.getEmailId());
        assertEquals(users.getPhoneNumber(), userRequestDTO.getPhoneNumber());
    }

    @Test
    void shouldMapAllFieldsFromEntityToResponseDto() {
        Users user = new Users();
        user.setUserName("Mark");
        user.setEmailId("mark@gmail.com");
        user.setPhoneNumber("9876543210");
        user.setRole(UserRole.valueOf("USER"));

        UserResponseDTO userResponseDTO = userMapper.toDTO(user);

        assertEquals(userResponseDTO.getUserName(), user.getUserName());
        assertEquals(userResponseDTO.getEmailId(), user.getEmailId());
        assertEquals(userResponseDTO.getPhoneNumber(), user.getPhoneNumber());
        
    }
}