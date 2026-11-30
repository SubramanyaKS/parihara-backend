package com.parihara.parihara.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintCommentRequestDTO {
    @NotBlank(message = "Comment message cannot be blank")
    @Size(max = 1000, message = "Comment cannot exceed 1000 characters")
    private String message;
}
