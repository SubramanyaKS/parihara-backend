package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.exceptions.ComplaintExceptions;
import com.parihara.parihara.mapper.ComplaintMapper;
import com.parihara.parihara.model.Category;
import com.parihara.parihara.model.Complaint;
import com.parihara.parihara.model.Users;
import com.parihara.parihara.repository.CategoryRepository;
import com.parihara.parihara.repository.ComplaintRepository;
import com.parihara.parihara.repository.UserRepository;
import com.parihara.parihara.service.ComplaintService;
import com.parihara.parihara.service.FileStorageService;
import com.parihara.parihara.util.AppConstant;
import com.parihara.parihara.util.ComplaintUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {
    private final ComplaintRepository repo;
    private final ComplaintMapper complaintMapper;

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final FileStorageService cloudinaryServiceImpl;

    private final ComplaintUtil util;

    @Override
    public PaginatedResponse<Complaint> getAllComplaint(Pageable pageable) {
        Page<Complaint> page = repo.findAll(pageable);

        return new PaginatedResponse<>(
                page.getContent(),
                page.getNumber() + 1, // Convert 0-based to 1-based page number for response
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.hasPrevious());
    }

    @Override
    public Complaint getComplaintById(UUID id) {
        return repo.findById(id).orElseThrow(() -> new ComplaintExceptions("Complaint not found with id: " + id));
    }

    @Override
    public List<Complaint> getComplaintByUserId(UUID userId) {
        List<Complaint> complaints = repo.findByUserId(userId);
        if (complaints == null) {
            throw new ComplaintExceptions("Complaint not found with id: " + userId);
        }
        return complaints;
    }

    @Override
    public String raiseComplaint(ComplaintRequestDTO dto, MultipartFile images) {
        log.info("Raising complaint for category={}", dto.getCategoryId());
        try {
            Users user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new ComplaintExceptions(AppConstant.NOCATEGORYFOUND));
            Complaint complaint = complaintMapper.toEntity(dto,user,category);
            // if (category == null) {
            //     // log.warn("Category '{}' not found", dto.getCategoryName());
            //     throw new ComplaintExceptions(AppConstant.NOCATEGORYFOUND);
            // }
            // String complaintId = generateComplaintId();
            // log.debug("Generated complaintId={}", complaintId);
            // complaint.setComplaintId(complaintId);

            if (images != null) {
                String url = cloudinaryServiceImpl.uploadFile(images);
                complaint.setImageUrl(url);
            }
            repo.save(complaint);

            // log.info("Complaint raised successfully complaintId={}", complaintId);
            return AppConstant.RAISECOMPLAINTSUCCESS;

        } catch (ComplaintExceptions e) {
            log.error("Complaint error: {}", e.getMessage());
            throw e;

        } catch (Exception e) {
            log.error("Unexpected error while raising complaint", e);
            throw new ComplaintExceptions("Something went wrong", e);
        }
    }

    @Override
    public String withdrawComplaint(UUID complaintId) {
        if (!repo.existsById(complaintId)) {
            log.error("Complaint not found with complaintId={}", complaintId);
            throw new ComplaintExceptions("Complaint not found with id: " + complaintId);
        }
        repo.deleteById(complaintId);
        log.info("Complaint withdrawn successfully complaintId={}", complaintId);

        return String.format("Complaint with id %s deleted successfully", complaintId);
    }

    // public String generateComplaintId() {
    //     boolean isUnique = false;
    //     String newId = "";
    //     Complaint c;
    //     while (!isUnique) {
    //         newId = util.generateId();
    //         c = repo.findById(newId).orElse(null);
    //         if (c == null) {
    //             isUnique = true;
    //         }
    //     }
    //     return newId;
    // }
}
