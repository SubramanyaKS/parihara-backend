package com.parihara.parihara.dto;

import com.parihara.parihara.enums.Severity;
import com.parihara.parihara.enums.Status;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintRequestDTO {
    // private String complaintId;
    @NotBlank
    private String title;
    @NotBlank
    private String location;

    private Double latitude;

    private Double longitude;

    @Size(min = 10, max = 1000)
    private String description;

    private UUID userId;

    @NotNull
    private UUID categoryId;

    private UUID wardId;

    private Status status;

    private Severity severity;

}
