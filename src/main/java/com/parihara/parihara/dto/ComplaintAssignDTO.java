package com.parihara.parihara.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintAssignDTO {
    @NotNull(message = "Officer ID is required")
    private UUID officerId;

    private String note;
}
