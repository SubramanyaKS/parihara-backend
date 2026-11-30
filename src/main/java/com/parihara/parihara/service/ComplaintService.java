package com.parihara.parihara.service;

import com.parihara.parihara.dto.ComplaintCommentResponseDTO;
import com.parihara.parihara.dto.ComplaintFeedbackDTO;
import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.dto.ComplaintStatusHistoryResponseDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.UpvoteResponseDTO;
import com.parihara.parihara.enums.Severity;
import com.parihara.parihara.enums.Status;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface ComplaintService {

    ComplaintResponseDTO raiseComplaint(ComplaintRequestDTO dto, MultipartFile images, UUID authenticatedUserId);

    List<ComplaintResponseDTO> getComplaintByUserId(UUID userId, UUID currentUserId);

    ComplaintResponseDTO getComplaintById(String id, UUID currentUserId);

    PaginatedResponse<ComplaintResponseDTO> getAllComplaint(Pageable pageable, UUID currentUserId);

    PaginatedResponse<ComplaintResponseDTO> getCommunityFeed(
            UUID categoryId, Status status, Severity severity, String search, Pageable pageable, UUID currentUserId);

    PaginatedResponse<ComplaintResponseDTO> getAssignedToOfficer(
            UUID officerId, Status status, Severity severity, Pageable pageable);

    ComplaintResponseDTO assignOfficer(String complaintId, UUID officerId, String note, UUID adminUserId);

    ComplaintResponseDTO updateComplaintStatus(String complaintId, Status newStatus, UUID actorUserId);

    ComplaintResponseDTO resolveComplaint(String complaintId, String note, MultipartFile resolutionImage, UUID actorUserId);

    List<ComplaintStatusHistoryResponseDTO> getStatusHistory(String complaintId);

    UpvoteResponseDTO toggleUpvote(String complaintId, UUID authenticatedUserId);

    List<ComplaintCommentResponseDTO> getComments(String complaintId);

    ComplaintCommentResponseDTO addComment(String complaintId, String message, UUID authorId);

    ComplaintResponseDTO submitFeedback(String complaintId, ComplaintFeedbackDTO dto, UUID authenticatedUserId);

    ComplaintResponseDTO reopenComplaint(String complaintId, UUID authenticatedUserId);

    String withdrawComplaint(String complaintId, UUID authenticatedUserId, boolean isAdmin);
}
