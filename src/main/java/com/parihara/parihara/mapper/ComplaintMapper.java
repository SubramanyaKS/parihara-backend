package com.parihara.parihara.mapper;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.model.Category;
import com.parihara.parihara.model.Complaint;
import com.parihara.parihara.model.Users;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@Service
public class ComplaintMapper {
    public Complaint toEntity(ComplaintRequestDTO dto,Users user,
        Category category) {
        Objects.requireNonNull(dto, "ComplaintRequestDTO must not be null");
        Complaint complaint = new Complaint();
        complaint.setTitle(dto.getTitle());
        complaint.setDescription(dto.getDescription());
        complaint.setLocation(dto.getLocation());
        complaint.setStatus(dto.getStatus());
        complaint.setUser(user);
        complaint.setCategory(category);
        complaint.setCreatedOn(LocalDateTime.now());
        return complaint;

    }

    public ComplaintResponseDTO toDTO(Complaint complaint) {
        Objects.requireNonNull(complaint, "Complaint must not be null");
        ComplaintResponseDTO complaintResponseDTO = new ComplaintResponseDTO();
        complaintResponseDTO.setComplaintId(complaint.getComplaintId());
        complaintResponseDTO.setCategoryName(complaint.getCategory().getName());
        complaintResponseDTO.setTitle(complaint.getTitle());
        complaintResponseDTO.setDescription(complaint.getDescription());
        complaintResponseDTO.setImageUrl(complaint.getImageUrl());
        complaintResponseDTO.setLocation(complaint.getLocation());
        return complaintResponseDTO;
    }
}
