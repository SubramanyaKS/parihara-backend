package com.parihara.parihara.dto;

import com.parihara.parihara.enums.Status;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintStatusUpdateDTO {
    @NotNull(message = "Status is required")
    private Status status;
}
