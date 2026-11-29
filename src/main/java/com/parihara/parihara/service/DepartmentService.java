package com.parihara.parihara.service;

import com.parihara.parihara.dto.DepartmentRequestDTO;
import com.parihara.parihara.dto.DepartmentResponseDTO;

import java.util.List;
import java.util.UUID;

public interface DepartmentService {
    DepartmentResponseDTO createDepartment(DepartmentRequestDTO request);

    List<DepartmentResponseDTO> getAllDepartments();

    DepartmentResponseDTO updateDepartment(UUID id, DepartmentRequestDTO request);

    String deleteDepartment(UUID id);
}
