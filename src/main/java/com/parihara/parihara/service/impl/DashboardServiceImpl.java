package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.DashboardStatsResponseDTO;
import com.parihara.parihara.enums.Status;
import com.parihara.parihara.enums.UserRole;
import com.parihara.parihara.model.Complaint;
import com.parihara.parihara.repository.ComplaintRepository;
import com.parihara.parihara.repository.UserRepository;
import com.parihara.parihara.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsResponseDTO getStats(UUID currentUserId, UserRole role) {
        boolean isAdmin = role == UserRole.ADMIN;
        List<Complaint> complaints = isAdmin
                ? complaintRepository.findAll()
                : complaintRepository.findAll((root, query, cb) ->
                        cb.equal(root.get("assignedOfficer").get("userId"), currentUserId));

        LocalDateTime now = LocalDateTime.now();

        long total = complaints.size();
        long open = 0;
        long inProgress = 0;
        long resolved = 0;
        long rejected = 0;
        long overdue = 0;
        long ratingSum = 0;
        long ratingCount = 0;

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Status s : Status.values()) {
            byStatus.put(s.name(), 0L);
        }
        Map<String, Long> byCategory = new LinkedHashMap<>();
        Map<String, Long> bySeverity = new LinkedHashMap<>();

        for (Complaint c : complaints) {
            Status status = c.getStatus() != null ? c.getStatus() : Status.SUBMITTED;
            byStatus.merge(status.name(), 1L, Long::sum);

            if (status == Status.RESOLVED) {
                resolved++;
            } else if (status == Status.REJECTED) {
                rejected++;
            } else {
                open++;
                if (status == Status.IN_PROGRESS) {
                    inProgress++;
                }
                if (c.getSlaDeadline() != null && c.getSlaDeadline().isBefore(now)) {
                    overdue++;
                }
            }

            if (c.getCategory() != null && c.getCategory().getName() != null) {
                byCategory.merge(c.getCategory().getName(), 1L, Long::sum);
            }
            if (c.getSeverity() != null) {
                bySeverity.merge(c.getSeverity().name(), 1L, Long::sum);
            }
            if (c.getRating() != null) {
                ratingSum += c.getRating();
                ratingCount++;
            }
        }

        Double avgRating = ratingCount > 0
                ? Math.round((ratingSum * 10.0) / ratingCount) / 10.0
                : null;

        long totalUsers = isAdmin ? userRepository.count() : 0;
        long totalOfficers = isAdmin ? userRepository.countByRole(UserRole.OFFICER) : 0;

        return DashboardStatsResponseDTO.builder()
                .scope(isAdmin ? "ALL" : "ASSIGNED")
                .totalComplaints(total)
                .openComplaints(open)
                .inProgressComplaints(inProgress)
                .resolvedComplaints(resolved)
                .rejectedComplaints(rejected)
                .overdueComplaints(overdue)
                .totalUsers(totalUsers)
                .totalOfficers(totalOfficers)
                .averageRating(avgRating)
                .complaintsByStatus(byStatus)
                .complaintsByCategory(byCategory)
                .complaintsBySeverity(bySeverity)
                .build();
    }
}
