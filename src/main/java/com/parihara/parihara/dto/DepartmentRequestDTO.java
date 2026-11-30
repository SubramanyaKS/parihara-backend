package com.parihara.parihara.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentRequestDTO {
    @NotBlank(message = "Department name is required")
    @Size(max = 150)
    private String name;

    @Email(message = "Invalid email")
    @Size(max = 255)
    private String email;

    @Size(max = 15)
    private String phoneNumber;
}
