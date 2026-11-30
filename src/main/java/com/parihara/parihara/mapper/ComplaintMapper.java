package com.parihara.parihara.mapper;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.enums.Severity;
import com.parihara.parihara.enums.Status;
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
    public Complaint toEntity(ComplaintRequestDTO dto, Users user,
        Category category) {
        Objects.requireNonNull(dto, "ComplaintRequestDTO must not be null");
        Complaint complaint = new Complaint();
        complaint.setTitle(dto.getTitle());
        complaint.setDescription(dto.getDescription());
        complaint.setLocation(dto.getLocation());
        complaint.setLatitude(dto.getLatitude());
        complaint.setLongitude(dto.getLongitude());
        complaint.setStatus(dto.getStatus() != null ? dto.getStatus() : Status.SUBMITTED);
        complaint.setSeverity(dto.getSeverity() != null ? dto.getSeverity() : Severity.LOW);
        complaint.setUser(user);
        complaint.setCategory(category);
        complaint.setSlaDeadline(LocalDateTime.now().plusHours(category.getDefaultSlaHours()));
        return complaint;
    }

    public ComplaintResponseDTO toDTO(Complaint complaint) {
        return toDTO(complaint, false);
    }

    public ComplaintResponseDTO toDTO(Complaint complaint, boolean upvotedByMe) {
        Objects.requireNonNull(complaint, "Complaint must not be null");
        ComplaintResponseDTO dto = new ComplaintResponseDTO();
        dto.setComplaintId(complaint.getComplaintId());
        dto.setTitle(complaint.getTitle());
        dto.setDescription(complaint.getDescription());
        dto.setLocation(complaint.getLocation());
        dto.setLatitude(complaint.getLatitude());
        dto.setLongitude(complaint.getLongitude());
        dto.setStatus(complaint.getStatus());
        dto.setSeverity(complaint.getSeverity());
        if (complaint.getCategory() != null) {
            dto.setCategoryId(complaint.getCategory().getCategoryId());
            dto.setCategoryName(complaint.getCategory().getName());
        }
        if (complaint.getUser() != null) {
            dto.setUserId(complaint.getUser().getUserId());
            dto.setUserName(complaint.getUser().getUserName());
        }
        if (complaint.getAssignedOfficer() != null) {
            dto.setAssignedOfficerId(complaint.getAssignedOfficer().getUserId());
            dto.setAssignedOfficerName(complaint.getAssignedOfficer().getUserName());
        }
        if (complaint.getWard() != null) {
            dto.setWardId(complaint.getWard().getId());
            dto.setWardName(complaint.getWard().getName());
        }
        dto.setUpvoteCount(complaint.getUpvoteCount());
        dto.setUpvotedByMe(upvotedByMe);
        dto.setImageUrl(complaint.getImageUrl());
        dto.setResolutionImageUrl(complaint.getResolutionImageUrl());
        dto.setResolutionNote(complaint.getResolutionNote());
        dto.setCreatedAt(complaint.getCreatedAt());
        dto.setUpdatedAt(complaint.getUpdatedAt());
        dto.setSlaDeadline(complaint.getSlaDeadline());
        dto.setResolvedAt(complaint.getResolvedAt());
        dto.setRating(complaint.getRating());
        dto.setFeedback(complaint.getFeedback());
        return dto;
    }
}
