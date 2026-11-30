package com.parihara.parihara.controller;

import com.parihara.parihara.dto.ComplaintAssignDTO;
import com.parihara.parihara.dto.ComplaintCommentRequestDTO;
import com.parihara.parihara.dto.ComplaintCommentResponseDTO;
import com.parihara.parihara.dto.ComplaintFeedbackDTO;
import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.dto.ComplaintStatusHistoryResponseDTO;
import com.parihara.parihara.dto.ComplaintStatusUpdateDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.UpvoteResponseDTO;
import com.parihara.parihara.enums.Severity;
import com.parihara.parihara.enums.Status;
import com.parihara.parihara.enums.UserRole;
import com.parihara.parihara.model.AuthenticatedUser;
import com.parihara.parihara.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/complaint")
public class ComplaintController {

    private final ComplaintService service;

    public ComplaintController(ComplaintService service) {
        this.service = service;
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'OFFICER')")
    @GetMapping("/all")
    public ResponseEntity<PaginatedResponse<ComplaintResponseDTO>> getAllComplaint(
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "5") int pageSize,
            @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
            @RequestParam(required = false, defaultValue = "DESC") String sortDir,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        Sort sort = sortDir.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        int zeroBasedPageNo = Math.max(pageNo - 1, 0);
        return ResponseEntity.ok(service.getAllComplaint(PageRequest.of(zeroBasedPageNo, pageSize, sort), currentUser.getUserId()));
    }

    @GetMapping("/feed")
    public ResponseEntity<PaginatedResponse<ComplaintResponseDTO>> getCommunityFeed(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) String q,
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "10") int pageSize,
            @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
            @RequestParam(required = false, defaultValue = "DESC") String sortDir,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        Sort sort = sortDir.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        int zeroBasedPageNo = Math.max(pageNo - 1, 0);
        return ResponseEntity.ok(service.getCommunityFeed(
                categoryId, status, severity, q, PageRequest.of(zeroBasedPageNo, pageSize, sort), currentUser.getUserId()));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ComplaintResponseDTO>> getMyComplaints(
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.getComplaintByUserId(currentUser.getUserId(), currentUser.getUserId()));
    }

    @GetMapping("/{complaintId}")
    public ResponseEntity<ComplaintResponseDTO> getComplaintById(
            @PathVariable String complaintId,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.getComplaintById(complaintId, currentUser.getUserId()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ComplaintResponseDTO>> getComplaintByUserId(
            @PathVariable UUID userId,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        boolean isPrivileged = currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.OFFICER;
        if (!isPrivileged && !currentUser.getUserId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to view another user's complaints");
        }
        return ResponseEntity.ok(service.getComplaintByUserId(userId, currentUser.getUserId()));
    }

    @PostMapping(
            value = "/raise",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ComplaintResponseDTO> raiseComplaint(
            @Valid @RequestPart("complaint") ComplaintRequestDTO complaint,
            @RequestPart(value = "images", required = false) MultipartFile images,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        ComplaintResponseDTO created = service.raiseComplaint(complaint, images, currentUser.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'OFFICER')")
    @GetMapping("/assigned-to-me")
    public ResponseEntity<PaginatedResponse<ComplaintResponseDTO>> getAssignedToMe(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "10") int pageSize,
            @RequestParam(required = false, defaultValue = "slaDeadline") String sortBy,
            @RequestParam(required = false, defaultValue = "ASC") String sortDir,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        Sort sort = sortDir.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        int zeroBasedPageNo = Math.max(pageNo - 1, 0);
        return ResponseEntity.ok(service.getAssignedToOfficer(
                currentUser.getUserId(), status, severity, PageRequest.of(zeroBasedPageNo, pageSize, sort)));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/{complaintId}/assign")
    public ResponseEntity<ComplaintResponseDTO> assignOfficer(
            @PathVariable String complaintId,
            @Valid @RequestBody ComplaintAssignDTO assignDTO,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.assignOfficer(
                complaintId, assignDTO.getOfficerId(), assignDTO.getNote(), currentUser.getUserId()));
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'OFFICER')")
    @PatchMapping("/{complaintId}/status")
    public ResponseEntity<ComplaintResponseDTO> updateComplaintStatus(
            @PathVariable String complaintId,
            @Valid @RequestBody ComplaintStatusUpdateDTO statusUpdateDTO,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.updateComplaintStatus(
                complaintId, statusUpdateDTO.getStatus(), currentUser.getUserId()));
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'OFFICER')")
    @PostMapping(value = "/{complaintId}/resolve", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ComplaintResponseDTO> resolveComplaint(
            @PathVariable String complaintId,
            @RequestPart(value = "note", required = false) String note,
            @RequestPart(value = "image", required = false) MultipartFile image,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.resolveComplaint(complaintId, note, image, currentUser.getUserId()));
    }

    @GetMapping("/{complaintId}/history")
    public ResponseEntity<List<ComplaintStatusHistoryResponseDTO>> getStatusHistory(@PathVariable String complaintId) {
        return ResponseEntity.ok(service.getStatusHistory(complaintId));
    }

    @PostMapping("/{complaintId}/upvote")
    public ResponseEntity<UpvoteResponseDTO> toggleUpvote(
            @PathVariable String complaintId,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.toggleUpvote(complaintId, currentUser.getUserId()));
    }

    @GetMapping("/{complaintId}/comments")
    public ResponseEntity<List<ComplaintCommentResponseDTO>> getComments(@PathVariable String complaintId) {
        return ResponseEntity.ok(service.getComments(complaintId));
    }

    @PostMapping("/{complaintId}/comments")
    public ResponseEntity<ComplaintCommentResponseDTO> addComment(
            @PathVariable String complaintId,
            @Valid @RequestBody ComplaintCommentRequestDTO request,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        ComplaintCommentResponseDTO created = service.addComment(complaintId, request.getMessage(), currentUser.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{complaintId}/feedback")
    public ResponseEntity<ComplaintResponseDTO> submitFeedback(
            @PathVariable String complaintId,
            @Valid @RequestBody ComplaintFeedbackDTO feedbackDTO,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.submitFeedback(complaintId, feedbackDTO, currentUser.getUserId()));
    }

    @PostMapping("/{complaintId}/reopen")
    public ResponseEntity<ComplaintResponseDTO> reopenComplaint(
            @PathVariable String complaintId,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.reopenComplaint(complaintId, currentUser.getUserId()));
    }

    @DeleteMapping("/{complaintId}")
    public ResponseEntity<Map<String, String>> withdrawComplaint(
            @PathVariable String complaintId,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN;
        String response = service.withdrawComplaint(complaintId, currentUser.getUserId(), isAdmin);
        return ResponseEntity.ok(Map.of("message", response));
    }
}
