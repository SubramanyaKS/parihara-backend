package com.parihara.parihara.model;


import com.parihara.parihara.enums.Status;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Builder
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Complaint {

    @Setter
    @Id
    private String complaintId;
    private String description;
    private String title;

    @Enumerated(EnumType.STRING)
    private Status status = Status.SUBMITTED;
    private String location;
    private String userId;
    private String categoryName;
    private String imageUrl;
    private LocalDateTime createdOn;

}
