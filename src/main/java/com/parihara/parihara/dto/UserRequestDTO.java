package com.parihara.parihara.dto;

import com.parihara.parihara.enums.UserRole;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRequestDTO {
    private UUID userId;
    @NotBlank
    private String userName;
    @NotBlank
    @Pattern(regexp = "^[0-9]{10}$")
    private String phoneNumber;
    @Email
    @NotBlank
    private String emailId;
    @Size(min = 8)
    private String password;
    @Enumerated(EnumType.STRING)
    private UserRole role = UserRole.USER;
}
