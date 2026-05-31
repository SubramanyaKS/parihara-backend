package com.parihara.parihara.service;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.model.Complaint;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public interface ComplaintService {

    String raiseComplaint(ComplaintRequestDTO dto, MultipartFile images);

    List<Complaint> getComplaintByUserId(String userId);

    Complaint getComplaintById(String id);

    PaginatedResponse<Complaint> getAllComplaint(Pageable pageable);

    String withdrawComplaint(String complaintId);
}
