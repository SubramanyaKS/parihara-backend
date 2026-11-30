package com.parihara.parihara.controller;

import com.parihara.parihara.dto.DashboardStatsResponseDTO;
import com.parihara.parihara.model.AuthenticatedUser;
import com.parihara.parihara.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    @PreAuthorize("hasAnyAuthority('ADMIN', 'OFFICER')")
    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsResponseDTO> getStats(
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(dashboardService.getStats(currentUser.getUserId(), currentUser.getRole()));
    }
}
