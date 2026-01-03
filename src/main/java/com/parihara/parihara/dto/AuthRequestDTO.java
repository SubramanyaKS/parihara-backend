package com.parihara.parihara.dto;

import com.parihara.parihara.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthRequestDTO {
    @NotBlank
    private String userName;
    @NotBlank
    private String password;
    private UserRole role;

}
