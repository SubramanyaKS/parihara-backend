package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.DashboardStatsResponseDTO;
import com.parihara.parihara.enums.Severity;
import com.parihara.parihara.enums.Status;
import com.parihara.parihara.enums.UserRole;
import com.parihara.parihara.model.Category;
import com.parihara.parihara.model.Complaint;
import com.parihara.parihara.repository.ComplaintRepository;
import com.parihara.parihara.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Dashboard Service Implementation Test")
class DashboardServiceImplTest {

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private UserRepository userRepository;

    @Test
    void getStatsForAdminAggregatesCountsAndAverageRating() {
        Category water = Category.builder().name("Water Supply").build();
        Category roads = Category.builder().name("Roads").build();

        Complaint openOverdue = Complaint.builder()
                .status(Status.IN_PROGRESS)
                .severity(Severity.HIGH)
                .category(water)
                .slaDeadline(LocalDateTime.now().minusHours(2))
                .build();

        Complaint resolvedRated = Complaint.builder()
                .status(Status.RESOLVED)
                .severity(Severity.LOW)
                .category(roads)
                .rating(4)
                .build();

        when(complaintRepository.findAll()).thenReturn(List.of(openOverdue, resolvedRated));
        when(userRepository.count()).thenReturn(25L);
        when(userRepository.countByRole(UserRole.OFFICER)).thenReturn(5L);

        DashboardStatsResponseDTO stats = dashboardService.getStats(UUID.randomUUID(), UserRole.ADMIN);

        assertEquals("ALL", stats.getScope());
        assertEquals(2, stats.getTotalComplaints());
        assertEquals(1, stats.getOpenComplaints());
        assertEquals(1, stats.getInProgressComplaints());
        assertEquals(1, stats.getResolvedComplaints());
        assertEquals(1, stats.getOverdueComplaints());
        assertEquals(25L, stats.getTotalUsers());
        assertEquals(5L, stats.getTotalOfficers());
        assertEquals(4.0, stats.getAverageRating());
        assertEquals(1L, stats.getComplaintsByCategory().get("Water Supply"));
    }
}
