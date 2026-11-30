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
public class CategoryResponseDTO {
    private UUID categoryId;
    private String name;
    private String icon;
    private int defaultSlaHours;
    private UUID departmentId;
    private String departmentName;
}
