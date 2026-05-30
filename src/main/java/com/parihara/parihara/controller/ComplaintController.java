package com.parihara.parihara.controller;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.model.Complaint;
import com.parihara.parihara.service.ComplaintService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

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
    public ResponseEntity<List<Complaint>> getAllComplaint(@RequestParam(required = false, defaultValue = "1") int pageNo, @RequestParam(required = false, defaultValue = "5") int pageSize, @RequestParam(required = false, defaultValue = "title") String sortBy, @RequestParam(required = false, defaultValue = "ASC") String sortDir) {
        Sort sort = null;
        if (sortDir.equalsIgnoreCase("ASC")) {
            sort = Sort.by(sortBy).ascending();
        } else {
            sort = Sort.by(sortBy).descending();
        }
        List<Complaint> list = service.getAllComplaint(PageRequest.of(pageNo, pageSize, sort));
        if (list != null) {
            return new ResponseEntity<>(list, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/{complaintId}")
    public ResponseEntity<Complaint> getComplaintById(@PathVariable String complaintId) {
        Complaint complaint = service.getComplaintById(complaintId);
        return new ResponseEntity<>(complaint, HttpStatus.OK);

    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Complaint>> getComplaintByUserId(@PathVariable String userId) {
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
            @RequestPart("complaint") ComplaintRequestDTO complaint,
            @RequestPart(value = "images", required = false) MultipartFile images
    ) {
        String response = service.raiseComplaint(complaint, images);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @DeleteMapping("/{complaintId}")
    public ResponseEntity<String> withdrawComplaint(@PathVariable String complaintId) {
        String response = service.withdrawComplaint(complaintId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
