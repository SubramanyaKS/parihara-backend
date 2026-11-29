package com.parihara.parihara.controller;

import com.parihara.parihara.dto.WardRequestDTO;
import com.parihara.parihara.dto.WardResponseDTO;
import com.parihara.parihara.service.WardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/wards")
public class WardController {

    private final WardService wardService;

    @GetMapping("/all")
    public ResponseEntity<List<WardResponseDTO>> getAllWards() {
        return ResponseEntity.ok(wardService.getAllWards());
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/admin/add")
    public ResponseEntity<WardResponseDTO> createWard(@Valid @RequestBody WardRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(wardService.createWard(request));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/admin/{id}")
    public ResponseEntity<WardResponseDTO> updateWard(
            @PathVariable UUID id,
            @Valid @RequestBody WardRequestDTO request) {
        return ResponseEntity.ok(wardService.updateWard(id, request));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Map<String, String>> deleteWard(@PathVariable UUID id) {
        return ResponseEntity.ok(Map.of("message", wardService.deleteWard(id)));
    }
}
