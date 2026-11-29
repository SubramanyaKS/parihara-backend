package com.parihara.parihara.dto;


import com.parihara.parihara.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDTO {
    private UUID userId;
    private String userName;
    private String phoneNumber;
    private String emailId;
    private String profileUrl;
    private UserRole role;
    private boolean enabled;
    private UUID departmentId;
    private String departmentName;
    private UUID wardId;
    private String wardName;
}
