package com.parihara.parihara.dto;

import com.parihara.parihara.enums.Severity;
import com.parihara.parihara.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintResponseDTO {
    private UUID complaintId;
    private String title;
    private String location;
    private String description;
    private Status status;
    private Severity severity;
    private UUID categoryId;
    private String categoryName;
    private UUID userId;
    private String userName;
    private Integer upvoteCount;
    private String imageUrl;
    private Instant createdAt;
    private Instant updatedAt;
    private LocalDateTime slaDeadline;
    private LocalDateTime resolvedAt;
}
