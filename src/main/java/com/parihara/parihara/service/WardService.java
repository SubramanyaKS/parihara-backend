package com.parihara.parihara.service;

import com.parihara.parihara.dto.WardRequestDTO;
import com.parihara.parihara.dto.WardResponseDTO;

import java.util.List;
import java.util.UUID;

public interface WardService {
    WardResponseDTO createWard(WardRequestDTO request);

    List<WardResponseDTO> getAllWards();

    WardResponseDTO updateWard(UUID id, WardRequestDTO request);

    String deleteWard(UUID id);
}
