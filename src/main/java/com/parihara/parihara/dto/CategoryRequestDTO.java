package com.parihara.parihara.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequestDTO {
    @NotBlank(message = "Category name is required")
    @Size(max = 100)
    private String name;

    @Size(max = 50)
    private String icon;

    @Min(value = 1, message = "Default SLA hours must be at least 1")
    private Integer defaultSlaHours;

    private java.util.UUID departmentId;
}
