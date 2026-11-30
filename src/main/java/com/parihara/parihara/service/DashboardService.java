package com.parihara.parihara.service;

import com.parihara.parihara.dto.DashboardStatsResponseDTO;
import com.parihara.parihara.enums.UserRole;

import java.util.UUID;

public interface DashboardService {
    DashboardStatsResponseDTO getStats(UUID currentUserId, UserRole role);
}
