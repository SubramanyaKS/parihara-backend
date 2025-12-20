package com.parihara.parihara.mapper;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.model.Complaint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@Service
public class ComplaintMapper {
    public Complaint toEntity(ComplaintRequestDTO dto) {
        Objects.requireNonNull(dto, "ComplaintRequestDTO must not be null");
        Complaint complaint = new Complaint();
        complaint.setTitle(dto.getTitle());
        complaint.setDescription(dto.getDescription());
        complaint.setLocation(dto.getLocation());
        complaint.setStatus(dto.getStatus());
        complaint.setUserId(dto.getUserId());
        complaint.setCategoryName(dto.getCategoryName());
        complaint.setCreatedOn(LocalDateTime.now());
        return complaint;

    }

    public ComplaintResponseDTO toDTO(Complaint complaint) {
        Objects.requireNonNull(complaint, "Complaint must not be null");
        ComplaintResponseDTO complaintResponseDTO = new ComplaintResponseDTO();
        complaintResponseDTO.setComplaintId(complaint.getComplaintId());
        complaintResponseDTO.setCategoryName(complaint.getCategoryName());
        complaintResponseDTO.setTitle(complaint.getTitle());
        complaintResponseDTO.setDescription(complaint.getDescription());
        complaintResponseDTO.setImageUrl(complaint.getImageUrl());
        complaintResponseDTO.setLocation(complaint.getLocation());
        return complaintResponseDTO;
    }
}
