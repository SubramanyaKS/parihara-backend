package com.parihara.parihara.controller;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.model.Complaint;
import com.parihara.parihara.service.ComplaintService;

import jakarta.validation.Valid;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/api/v1/complaint")
public class ComplaintController {

    private final ComplaintService service;


    public ComplaintController(ComplaintService service) {
        this.service = service;
    }

    @PreAuthorize("ADMIN")
    @GetMapping("/all")
    public ResponseEntity<PaginatedResponse<Complaint>> getAllComplaint(@RequestParam(required = false, defaultValue = "1") int pageNo, @RequestParam(required = false, defaultValue = "5") int pageSize, @RequestParam(required = false, defaultValue = "title") String sortBy, @RequestParam(required = false, defaultValue = "ASC") String sortDir) {
        Sort sort = null;
        if (sortDir.equalsIgnoreCase("ASC")) {
            sort = Sort.by(sortBy).ascending();
        } else {
            sort = Sort.by(sortBy).descending();
        }
        // Convert 1-based page number to 0-based for PageRequest
        int zeroBasedPageNo = pageNo - 1;
        if (zeroBasedPageNo < 0) {
            zeroBasedPageNo = 0;
        }
        PaginatedResponse<Complaint> response = service.getAllComplaint(PageRequest.of(zeroBasedPageNo, pageSize, sort));
        if (response != null && response.getContent() != null) {
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/{complaintId}")
    public ResponseEntity<Complaint> getComplaintById(@Valid @PathVariable UUID complaintId) {
        Complaint complaint = service.getComplaintById(complaintId);
        return new ResponseEntity<>(complaint, HttpStatus.OK);

    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Complaint>> getComplaintByUserId(@PathVariable UUID userId) {
        List<Complaint> complaint = service.getComplaintByUserId(userId);
        if (complaint != null) {
            return new ResponseEntity<>(complaint, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PostMapping(
            value = "/raise",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<String> raiseComplaint(
            @Valid @RequestPart("complaint") ComplaintRequestDTO complaint,
            @RequestPart(value = "images", required = false) MultipartFile images
    ) {
        String response = service.raiseComplaint(complaint, images);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @DeleteMapping("/{complaintId}")
    public ResponseEntity<String> withdrawComplaint(@PathVariable UUID complaintId) {
        String response = service.withdrawComplaint(complaintId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
