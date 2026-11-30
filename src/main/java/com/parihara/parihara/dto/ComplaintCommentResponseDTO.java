package com.parihara.parihara.dto;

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
public class ComplaintCommentResponseDTO {
    private UUID commentId;
    private UUID complaintId;
    private UUID authorId;
    private String authorName;
    private UserRole authorRole;
    private String message;
    private Instant createdAt;
}
