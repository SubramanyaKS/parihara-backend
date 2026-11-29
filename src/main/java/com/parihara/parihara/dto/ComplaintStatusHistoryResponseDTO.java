package com.parihara.parihara.dto;

import com.parihara.parihara.enums.Status;
import com.parihara.parihara.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintStatusHistoryResponseDTO {
    private UUID id;
    private UUID complaintId;
    private Status fromStatus;
    private Status toStatus;
    private UUID changedById;
    private String changedByName;
    private UserRole changedByRole;
    private String note;
    private Instant createdAt;
}
