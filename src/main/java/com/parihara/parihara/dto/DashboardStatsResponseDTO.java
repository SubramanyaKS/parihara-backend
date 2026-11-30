package com.parihara.parihara.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponseDTO {
    private String scope; // "ALL" for ADMIN, "ASSIGNED" for OFFICER
    private long totalComplaints;
    private long openComplaints;
    private long inProgressComplaints;
    private long resolvedComplaints;
    private long rejectedComplaints;
    private long overdueComplaints;
    private long totalUsers;
    private long totalOfficers;
    private Double averageRating;
    private Map<String, Long> complaintsByStatus;
    private Map<String, Long> complaintsByCategory;
    private Map<String, Long> complaintsBySeverity;
}
