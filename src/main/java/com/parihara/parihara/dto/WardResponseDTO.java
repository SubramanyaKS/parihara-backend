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
public class WardResponseDTO {
    private UUID id;
    private String name;
    private String city;
    private String state;
    private String councillorName;
    private String councillorContact;
}
