package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.WardRequestDTO;
import com.parihara.parihara.dto.WardResponseDTO;
import com.parihara.parihara.model.Ward;
import com.parihara.parihara.repository.WardRepository;
import com.parihara.parihara.service.WardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WardServiceImpl implements WardService {

    private final WardRepository wardRepository;

    @Override
    @Transactional
    public WardResponseDTO createWard(WardRequestDTO request) {
        Ward ward = Ward.builder()
                .name(request.getName().trim())
                .city(request.getCity().trim())
                .state(request.getState().trim())
                .councillorName(request.getCouncillorName())
                .councillorContact(request.getCouncillorContact())
                .build();
        return toDTO(wardRepository.save(ward));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WardResponseDTO> getAllWards() {
        return wardRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public WardResponseDTO updateWard(UUID id, WardRequestDTO request) {
        Ward ward = wardRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Ward not found with id: " + id));
        ward.setName(request.getName().trim());
        ward.setCity(request.getCity().trim());
        ward.setState(request.getState().trim());
        ward.setCouncillorName(request.getCouncillorName());
        ward.setCouncillorContact(request.getCouncillorContact());
        return toDTO(wardRepository.save(ward));
    }

    @Override
    @Transactional
    public String deleteWard(UUID id) {
        if (!wardRepository.existsById(id)) {
            throw new IllegalArgumentException("Ward not found with id: " + id);
        }
        wardRepository.deleteById(id);
        return String.format("Ward with id %s deleted successfully", id);
    }

    private WardResponseDTO toDTO(Ward ward) {
        return WardResponseDTO.builder()
                .id(ward.getId())
                .name(ward.getName())
                .city(ward.getCity())
                .state(ward.getState())
                .councillorName(ward.getCouncillorName())
                .councillorContact(ward.getCouncillorContact())
                .build();
    }
}
