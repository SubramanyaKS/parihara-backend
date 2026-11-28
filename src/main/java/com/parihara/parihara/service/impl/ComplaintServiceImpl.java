package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.UpvoteResponseDTO;
import com.parihara.parihara.enums.Status;
import com.parihara.parihara.exceptions.ComplaintExceptions;
import com.parihara.parihara.mapper.ComplaintMapper;
import com.parihara.parihara.model.Category;
import com.parihara.parihara.model.Complaint;
import com.parihara.parihara.model.ComplaintUpvote;
import com.parihara.parihara.model.Users;
import com.parihara.parihara.repository.CategoryRepository;
import com.parihara.parihara.repository.ComplaintRepository;
import com.parihara.parihara.repository.ComplaintUpvoteRepository;
import com.parihara.parihara.repository.UserRepository;
import com.parihara.parihara.service.ComplaintService;
import com.parihara.parihara.service.FileStorageService;
import com.parihara.parihara.util.AppConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {
    private final ComplaintRepository repo;
    private final ComplaintUpvoteRepository upvoteRepository;
    private final ComplaintMapper complaintMapper;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<ComplaintResponseDTO> getAllComplaint(Pageable pageable) {
        Page<ComplaintResponseDTO> page = repo.findAll(pageable)
                .map(complaintMapper::toDTO);

        return new PaginatedResponse<>(
                page.getContent(),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.hasPrevious()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponseDTO getComplaintById(String id) {
        UUID complaintId = parseUuid(id, "Complaint id");
        Complaint complaint = repo.findById(complaintId).orElseThrow(() ->
                new ComplaintExceptions("Complaint not found with id: " + id));
        return complaintMapper.toDTO(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponseDTO> getComplaintByUserId(UUID userId) {
        List<Complaint> complaints = repo.findByUser_UserId(userId);
        if (complaints == null || complaints.isEmpty()) {
            return Collections.emptyList();
        }
        return complaints.stream()
                .map(complaintMapper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public ComplaintResponseDTO raiseComplaint(ComplaintRequestDTO dto, MultipartFile images, UUID authenticatedUserId) {
        log.info("Raising complaint for categoryId={} by userId={}", dto.getCategoryId(), authenticatedUserId);

        Users user = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new ComplaintExceptions("User not found with id: " + authenticatedUserId));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ComplaintExceptions(AppConstant.NOCATEGORYFOUND));

        Complaint complaint = complaintMapper.toEntity(dto, user, category);

        if (images != null && !images.isEmpty()) {
            String contentType = images.getContentType();
            if (contentType != null && !contentType.startsWith("image/")) {
                throw new IllegalArgumentException("Only image files are allowed");
            }
            try {
                String url = fileStorageService.uploadFile(images);
                complaint.setImageUrl(url);
            } catch (IOException e) {
                log.error("Image upload failed", e);
                throw new ComplaintExceptions("Failed to upload complaint image", e);
            }
        }

        Complaint saved = repo.save(complaint);
        log.info("Complaint raised successfully complaintId={}", saved.getComplaintId());
        return complaintMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public ComplaintResponseDTO updateComplaintStatus(String complaintId, Status newStatus) {
        UUID parsedComplaintId = parseUuid(complaintId, "Complaint id");
        Complaint complaint = repo.findById(parsedComplaintId)
                .orElseThrow(() -> new ComplaintExceptions("Complaint not found with id: " + complaintId));

        complaint.setStatus(newStatus);
        complaint.setResolvedAt(newStatus == Status.RESOLVED ? LocalDateTime.now() : null);
        Complaint saved = repo.save(complaint);
        log.info("Updated complaintId={} status to {}", complaintId, newStatus);
        return complaintMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public UpvoteResponseDTO toggleUpvote(String complaintId, UUID authenticatedUserId) {
        UUID parsedComplaintId = parseUuid(complaintId, "Complaint id");
        Complaint complaint = repo.findById(parsedComplaintId)
                .orElseThrow(() -> new ComplaintExceptions("Complaint not found with id: " + complaintId));

        Optional<ComplaintUpvote> existing = upvoteRepository
                .findByComplaint_ComplaintIdAndUser_UserId(parsedComplaintId, authenticatedUserId);

        int currentCount = complaint.getUpvoteCount() != null ? complaint.getUpvoteCount() : 0;
        boolean upvoted;

        if (existing.isPresent()) {
            upvoteRepository.delete(existing.get());
            complaint.setUpvoteCount(Math.max(0, currentCount - 1));
            upvoted = false;
        } else {
            Users user = userRepository.findById(authenticatedUserId)
                    .orElseThrow(() -> new ComplaintExceptions("User not found with id: " + authenticatedUserId));
            ComplaintUpvote upvote = ComplaintUpvote.builder()
                    .complaint(complaint)
                    .user(user)
                    .build();
            upvoteRepository.save(upvote);
            complaint.setUpvoteCount(currentCount + 1);
            upvoted = true;
        }

        Complaint saved = repo.save(complaint);
        return UpvoteResponseDTO.builder()
                .complaintId(saved.getComplaintId())
                .upvoteCount(saved.getUpvoteCount())
                .upvoted(upvoted)
                .build();
    }

    @Override
    @Transactional
    public String withdrawComplaint(String complaintId, UUID authenticatedUserId, boolean isAdmin) {
        UUID parsedComplaintId = parseUuid(complaintId, "Complaint id");
        Complaint complaint = repo.findById(parsedComplaintId)
                .orElseThrow(() -> {
                    log.error("Complaint not found with complaintId={}", complaintId);
                    return new ComplaintExceptions("Complaint not found with id: " + complaintId);
                });

        if (!isAdmin && !complaint.getUser().getUserId().equals(authenticatedUserId)) {
            throw new AccessDeniedException("You do not have permission to withdraw this complaint");
        }

        repo.delete(complaint);
        log.info("Complaint withdrawn successfully complaintId={}", complaintId);
        return String.format("Complaint with id %s deleted successfully", complaintId);
    }

    private UUID parseUuid(String value, String fieldName) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(fieldName + " is not a valid UUID: " + value, e);
        }
    }
}
