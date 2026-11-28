package com.parihara.parihara.controller;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.dto.ComplaintStatusUpdateDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.UpvoteResponseDTO;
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
@CrossOrigin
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
            @RequestParam(required = false, defaultValue = "title") String sortBy,
            @RequestParam(required = false, defaultValue = "ASC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        int zeroBasedPageNo = Math.max(pageNo - 1, 0);
        PaginatedResponse<ComplaintResponseDTO> response = service.getAllComplaint(PageRequest.of(zeroBasedPageNo, pageSize, sort));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<ComplaintResponseDTO>> getMyComplaints(
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.getComplaintByUserId(currentUser.getUserId()));
    }

    @GetMapping("/{complaintId}")
    public ResponseEntity<ComplaintResponseDTO> getComplaintById(@PathVariable String complaintId) {
        return ResponseEntity.ok(service.getComplaintById(complaintId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ComplaintResponseDTO>> getComplaintByUserId(
            @PathVariable UUID userId,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        boolean isPrivileged = currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.OFFICER;
        if (!isPrivileged && !currentUser.getUserId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to view another user's complaints");
        }
        return ResponseEntity.ok(service.getComplaintByUserId(userId));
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
    @PatchMapping("/{complaintId}/status")
    public ResponseEntity<ComplaintResponseDTO> updateComplaintStatus(
            @PathVariable String complaintId,
            @Valid @RequestBody ComplaintStatusUpdateDTO statusUpdateDTO) {
        return ResponseEntity.ok(service.updateComplaintStatus(complaintId, statusUpdateDTO.getStatus()));
    }

    @PostMapping("/{complaintId}/upvote")
    public ResponseEntity<UpvoteResponseDTO> toggleUpvote(
            @PathVariable String complaintId,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.toggleUpvote(complaintId, currentUser.getUserId()));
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
