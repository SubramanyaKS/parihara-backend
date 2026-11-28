package com.parihara.parihara.service;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.UpvoteResponseDTO;
import com.parihara.parihara.enums.Status;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface ComplaintService {

    ComplaintResponseDTO raiseComplaint(ComplaintRequestDTO dto, MultipartFile images, UUID authenticatedUserId);

    List<ComplaintResponseDTO> getComplaintByUserId(UUID userId);

    ComplaintResponseDTO getComplaintById(String id);

    PaginatedResponse<ComplaintResponseDTO> getAllComplaint(Pageable pageable);

    ComplaintResponseDTO updateComplaintStatus(String complaintId, Status newStatus);

    UpvoteResponseDTO toggleUpvote(String complaintId, UUID authenticatedUserId);

    String withdrawComplaint(String complaintId, UUID authenticatedUserId, boolean isAdmin);
}
