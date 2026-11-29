package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.ComplaintCommentResponseDTO;
import com.parihara.parihara.dto.ComplaintFeedbackDTO;
import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.dto.ComplaintStatusHistoryResponseDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.UpvoteResponseDTO;
import com.parihara.parihara.enums.Severity;
import com.parihara.parihara.enums.Status;
import com.parihara.parihara.enums.UserRole;
import com.parihara.parihara.exceptions.ComplaintExceptions;
import com.parihara.parihara.mapper.ComplaintMapper;
import com.parihara.parihara.model.Category;
import com.parihara.parihara.model.Complaint;
import com.parihara.parihara.model.ComplaintComment;
import com.parihara.parihara.model.ComplaintStatusHistory;
import com.parihara.parihara.model.ComplaintUpvote;
import com.parihara.parihara.model.Users;
import com.parihara.parihara.model.Ward;
import com.parihara.parihara.repository.CategoryRepository;
import com.parihara.parihara.repository.ComplaintCommentRepository;
import com.parihara.parihara.repository.ComplaintRepository;
import com.parihara.parihara.repository.ComplaintStatusHistoryRepository;
import com.parihara.parihara.repository.ComplaintUpvoteRepository;
import com.parihara.parihara.repository.UserRepository;
import com.parihara.parihara.repository.WardRepository;
import com.parihara.parihara.service.ComplaintService;
import com.parihara.parihara.service.FileStorageService;
import com.parihara.parihara.util.AppConstant;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {
    private final ComplaintRepository repo;
    private final ComplaintUpvoteRepository upvoteRepository;
    private final ComplaintCommentRepository commentRepository;
    private final ComplaintStatusHistoryRepository statusHistoryRepository;
    private final ComplaintMapper complaintMapper;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final WardRepository wardRepository;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<ComplaintResponseDTO> getAllComplaint(Pageable pageable, UUID currentUserId) {
        Page<Complaint> page = repo.findAll(pageable);
        return toPaginatedResponse(page, currentUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<ComplaintResponseDTO> getCommunityFeed(
            UUID categoryId, Status status, Severity severity, String search, Pageable pageable, UUID currentUserId) {
        Specification<Complaint> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("categoryId"), categoryId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (severity != null) {
                predicates.add(cb.equal(root.get("severity"), severity));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                Predicate titleMatch = cb.like(cb.lower(root.get("title")), pattern);
                Predicate descMatch = cb.like(cb.lower(root.get("description")), pattern);
                Predicate locMatch = cb.like(cb.lower(root.get("location")), pattern);
                predicates.add(cb.or(titleMatch, descMatch, locMatch));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Complaint> page = repo.findAll(spec, pageable);
        return toPaginatedResponse(page, currentUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponseDTO getComplaintById(String id, UUID currentUserId) {
        UUID complaintId = parseUuid(id, "Complaint id");
        Complaint complaint = repo.findById(complaintId).orElseThrow(() ->
                new ComplaintExceptions("Complaint not found with id: " + id));
        boolean upvotedByMe = currentUserId != null
                && upvoteRepository.existsByComplaint_ComplaintIdAndUser_UserId(complaintId, currentUserId);
        return complaintMapper.toDTO(complaint, upvotedByMe);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintResponseDTO> getComplaintByUserId(UUID userId, UUID currentUserId) {
        List<Complaint> complaints = repo.findByUser_UserId(userId);
        if (complaints == null || complaints.isEmpty()) {
            return Collections.emptyList();
        }
        Set<UUID> upvotedIds = resolveUpvotedIds(complaints, currentUserId);
        return complaints.stream()
                .map(c -> complaintMapper.toDTO(c, upvotedIds.contains(c.getComplaintId())))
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
        if (dto.getWardId() != null) {
            Ward ward = wardRepository.findById(dto.getWardId())
                    .orElseThrow(() -> new IllegalArgumentException("Ward not found with id: " + dto.getWardId()));
            complaint.setWard(ward);
        }
        int slaHours = category.getDefaultSlaHours() > 0 ? category.getDefaultSlaHours() : 72;
        complaint.setSlaDeadline(LocalDateTime.now().plusHours(slaHours));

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
        recordHistory(saved, null, saved.getStatus(), user, "Complaint submitted");
        log.info("Complaint raised successfully complaintId={}", saved.getComplaintId());
        return complaintMapper.toDTO(saved, false);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<ComplaintResponseDTO> getAssignedToOfficer(
            UUID officerId, Status status, Severity severity, Pageable pageable) {
        Specification<Complaint> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("assignedOfficer").get("userId"), officerId));
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (severity != null) {
                predicates.add(cb.equal(root.get("severity"), severity));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Complaint> page = repo.findAll(spec, pageable);
        return toPaginatedResponse(page, officerId);
    }

    @Override
    @Transactional
    public ComplaintResponseDTO assignOfficer(String complaintId, UUID officerId, String note, UUID adminUserId) {
        UUID parsedComplaintId = parseUuid(complaintId, "Complaint id");
        Complaint complaint = repo.findById(parsedComplaintId)
                .orElseThrow(() -> new ComplaintExceptions("Complaint not found with id: " + complaintId));

        Users officer = userRepository.findById(officerId)
                .orElseThrow(() -> new ComplaintExceptions("Officer not found with id: " + officerId));
        if (officer.getRole() != UserRole.OFFICER && officer.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("Target user must have OFFICER or ADMIN role");
        }

        Users admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ComplaintExceptions("Admin not found with id: " + adminUserId));

        Status previousStatus = complaint.getStatus();
        complaint.setAssignedOfficer(officer);
        if (previousStatus == Status.SUBMITTED || previousStatus == Status.ACKNOWLEDGED) {
            complaint.setStatus(Status.ASSIGNED);
        }

        Complaint saved = repo.save(complaint);
        String historyNote = (note != null && !note.isBlank())
                ? note.trim()
                : "Assigned to " + officer.getUserName();
        recordHistory(saved, previousStatus, saved.getStatus(), admin, historyNote);
        log.info("Assigned complaintId={} to officerId={}", complaintId, officerId);
        return complaintMapper.toDTO(saved, false);
    }

    @Override
    @Transactional
    public ComplaintResponseDTO updateComplaintStatus(String complaintId, Status newStatus, UUID actorUserId) {
        UUID parsedComplaintId = parseUuid(complaintId, "Complaint id");
        Complaint complaint = repo.findById(parsedComplaintId)
                .orElseThrow(() -> new ComplaintExceptions("Complaint not found with id: " + complaintId));
        Users actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ComplaintExceptions("User not found with id: " + actorUserId));

        Status previousStatus = complaint.getStatus();
        complaint.setStatus(newStatus);
        complaint.setResolvedAt(newStatus == Status.RESOLVED ? LocalDateTime.now() : null);
        Complaint saved = repo.save(complaint);
        recordHistory(saved, previousStatus, newStatus, actor, "Status updated to " + newStatus);
        log.info("Updated complaintId={} status to {}", complaintId, newStatus);
        return complaintMapper.toDTO(saved, false);
    }

    @Override
    @Transactional
    public ComplaintResponseDTO resolveComplaint(
            String complaintId, String note, MultipartFile resolutionImage, UUID actorUserId) {
        UUID parsedComplaintId = parseUuid(complaintId, "Complaint id");
        Complaint complaint = repo.findById(parsedComplaintId)
                .orElseThrow(() -> new ComplaintExceptions("Complaint not found with id: " + complaintId));
        Users actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new ComplaintExceptions("User not found with id: " + actorUserId));

        if (resolutionImage != null && !resolutionImage.isEmpty()) {
            String contentType = resolutionImage.getContentType();
            if (contentType != null && !contentType.startsWith("image/")) {
                throw new IllegalArgumentException("Only image files are allowed");
            }
            try {
                String url = fileStorageService.uploadFile(resolutionImage);
                complaint.setResolutionImageUrl(url);
            } catch (IOException e) {
                log.error("Resolution image upload failed", e);
                throw new ComplaintExceptions("Failed to upload resolution proof image", e);
            }
        }

        Status previousStatus = complaint.getStatus();
        complaint.setStatus(Status.RESOLVED);
        complaint.setResolvedAt(LocalDateTime.now());
        if (note != null && !note.isBlank()) {
            complaint.setResolutionNote(note.trim());
        }

        Complaint saved = repo.save(complaint);
        recordHistory(saved, previousStatus, Status.RESOLVED, actor,
                (note != null && !note.isBlank()) ? note.trim() : "Marked as resolved");
        log.info("Resolved complaintId={} by actorUserId={}", complaintId, actorUserId);
        return complaintMapper.toDTO(saved, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintStatusHistoryResponseDTO> getStatusHistory(String complaintId) {
        UUID parsedComplaintId = parseUuid(complaintId, "Complaint id");
        if (!repo.existsById(parsedComplaintId)) {
            throw new ComplaintExceptions("Complaint not found with id: " + complaintId);
        }
        return statusHistoryRepository.findByComplaint_ComplaintIdOrderByCreatedAtAsc(parsedComplaintId).stream()
                .map(h -> ComplaintStatusHistoryResponseDTO.builder()
                        .id(h.getId())
                        .complaintId(h.getComplaint().getComplaintId())
                        .fromStatus(h.getFromStatus())
                        .toStatus(h.getToStatus())
                        .changedById(h.getChangedBy().getUserId())
                        .changedByName(h.getChangedBy().getUserName())
                        .changedByRole(h.getChangedBy().getRole())
                        .note(h.getNote())
                        .createdAt(h.getCreatedAt())
                        .build())
                .toList();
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
    @Transactional(readOnly = true)
    public List<ComplaintCommentResponseDTO> getComments(String complaintId) {
        UUID parsedComplaintId = parseUuid(complaintId, "Complaint id");
        if (!repo.existsById(parsedComplaintId)) {
            throw new ComplaintExceptions("Complaint not found with id: " + complaintId);
        }
        return commentRepository.findByComplaint_ComplaintIdOrderByCreatedAtAsc(parsedComplaintId).stream()
                .map(this::toCommentDTO)
                .toList();
    }

    @Override
    @Transactional
    public ComplaintCommentResponseDTO addComment(String complaintId, String message, UUID authorId) {
        UUID parsedComplaintId = parseUuid(complaintId, "Complaint id");
        Complaint complaint = repo.findById(parsedComplaintId)
                .orElseThrow(() -> new ComplaintExceptions("Complaint not found with id: " + complaintId));
        Users author = userRepository.findById(authorId)
                .orElseThrow(() -> new ComplaintExceptions("User not found with id: " + authorId));

        ComplaintComment comment = ComplaintComment.builder()
                .complaint(complaint)
                .author(author)
                .message(message.trim())
                .build();

        ComplaintComment saved = commentRepository.save(comment);
        return toCommentDTO(saved);
    }

    @Override
    @Transactional
    public ComplaintResponseDTO submitFeedback(String complaintId, ComplaintFeedbackDTO dto, UUID authenticatedUserId) {
        UUID parsedComplaintId = parseUuid(complaintId, "Complaint id");
        Complaint complaint = repo.findById(parsedComplaintId)
                .orElseThrow(() -> new ComplaintExceptions("Complaint not found with id: " + complaintId));

        if (!complaint.getUser().getUserId().equals(authenticatedUserId)) {
            throw new AccessDeniedException("Only the complaint owner can submit feedback");
        }
        if (complaint.getStatus() != Status.RESOLVED) {
            throw new IllegalArgumentException("Feedback can only be submitted for resolved complaints");
        }

        complaint.setRating(dto.getRating());
        complaint.setFeedback(dto.getFeedback() != null ? dto.getFeedback().trim() : null);
        Complaint saved = repo.save(complaint);
        boolean upvotedByMe = upvoteRepository.existsByComplaint_ComplaintIdAndUser_UserId(parsedComplaintId, authenticatedUserId);
        return complaintMapper.toDTO(saved, upvotedByMe);
    }

    @Override
    @Transactional
    public ComplaintResponseDTO reopenComplaint(String complaintId, UUID authenticatedUserId) {
        UUID parsedComplaintId = parseUuid(complaintId, "Complaint id");
        Complaint complaint = repo.findById(parsedComplaintId)
                .orElseThrow(() -> new ComplaintExceptions("Complaint not found with id: " + complaintId));

        if (!complaint.getUser().getUserId().equals(authenticatedUserId)) {
            throw new AccessDeniedException("Only the complaint owner can reopen this complaint");
        }
        if (complaint.getStatus() != Status.RESOLVED && complaint.getStatus() != Status.REJECTED) {
            throw new IllegalArgumentException("Only resolved or rejected complaints can be reopened");
        }

        Status previousStatus = complaint.getStatus();
        complaint.setStatus(Status.SUBMITTED);
        complaint.setResolvedAt(null);
        int slaHours = complaint.getCategory() != null && complaint.getCategory().getDefaultSlaHours() > 0
                ? complaint.getCategory().getDefaultSlaHours()
                : 72;
        complaint.setSlaDeadline(LocalDateTime.now().plusHours(slaHours));

        Complaint saved = repo.save(complaint);
        recordHistory(saved, previousStatus, Status.SUBMITTED, complaint.getUser(), "Complaint reopened by citizen");
        boolean upvotedByMe = upvoteRepository.existsByComplaint_ComplaintIdAndUser_UserId(parsedComplaintId, authenticatedUserId);
        return complaintMapper.toDTO(saved, upvotedByMe);
    }

    private void recordHistory(Complaint complaint, Status fromStatus, Status toStatus, Users changedBy, String note) {
        ComplaintStatusHistory history = ComplaintStatusHistory.builder()
                .complaint(complaint)
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .changedBy(changedBy)
                .note(note)
                .build();
        statusHistoryRepository.save(history);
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

    private PaginatedResponse<ComplaintResponseDTO> toPaginatedResponse(Page<Complaint> page, UUID currentUserId) {
        List<Complaint> complaints = page.getContent();
        Set<UUID> upvotedIds = resolveUpvotedIds(complaints, currentUserId);
        List<ComplaintResponseDTO> content = complaints.stream()
                .map(c -> complaintMapper.toDTO(c, upvotedIds.contains(c.getComplaintId())))
                .toList();

        return new PaginatedResponse<>(
                content,
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.hasPrevious()
        );
    }

    private Set<UUID> resolveUpvotedIds(List<Complaint> complaints, UUID currentUserId) {
        if (currentUserId == null || complaints == null || complaints.isEmpty()) {
            return Collections.emptySet();
        }
        List<UUID> ids = complaints.stream()
                .map(Complaint::getComplaintId)
                .filter(java.util.Objects::nonNull)
                .toList();
        if (ids.isEmpty()) {
            return Collections.emptySet();
        }
        return upvoteRepository.findUpvotedComplaintIds(currentUserId, ids);
    }

    private ComplaintCommentResponseDTO toCommentDTO(ComplaintComment comment) {
        return ComplaintCommentResponseDTO.builder()
                .commentId(comment.getCommentId())
                .complaintId(comment.getComplaint().getComplaintId())
                .authorId(comment.getAuthor().getUserId())
                .authorName(comment.getAuthor().getUserName())
                .authorRole(comment.getAuthor().getRole())
                .message(comment.getMessage())
                .createdAt(comment.getCreatedAt())
                .build();
    }

    private UUID parseUuid(String value, String fieldName) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(fieldName + " is not a valid UUID: " + value, e);
        }
    }
}
