package com.parihara.parihara.dto;

import com.parihara.parihara.enums.Status;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintRequestDTO {
    private String complaintId;
    private String title;
    private String location;
    private String description;
    private String userId;
    private String categoryName;
    @Enumerated(EnumType.STRING)
    private Status status = Status.SUBMITTED;
    private LocalDateTime createdOn;
}
