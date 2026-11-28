package com.parihara.parihara.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpvoteResponseDTO {
    private UUID complaintId;
    private int upvoteCount;
    private boolean upvoted;
}
