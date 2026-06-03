package com.parihara.parihara.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintResponseDTO {
    private UUID complaintId;
    private String title;
    private String location;
    private String description;
    private String categoryName;
    private String imageUrl;
}
