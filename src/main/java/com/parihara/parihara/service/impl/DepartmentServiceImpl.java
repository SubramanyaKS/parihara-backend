package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.DepartmentRequestDTO;
import com.parihara.parihara.dto.DepartmentResponseDTO;
import com.parihara.parihara.model.Department;
import com.parihara.parihara.repository.DepartmentRepository;
import com.parihara.parihara.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional
    public DepartmentResponseDTO createDepartment(DepartmentRequestDTO request) {
        Department department = Department.builder()
                .name(request.getName().trim())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .build();
        return toDTO(departmentRepository.save(department));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponseDTO> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public DepartmentResponseDTO updateDepartment(UUID id, DepartmentRequestDTO request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found with id: " + id));
        department.setName(request.getName().trim());
        department.setEmail(request.getEmail());
        department.setPhoneNumber(request.getPhoneNumber());
        return toDTO(departmentRepository.save(department));
    }

    @Override
    @Transactional
    public String deleteDepartment(UUID id) {
        if (!departmentRepository.existsById(id)) {
            throw new IllegalArgumentException("Department not found with id: " + id);
        }
        departmentRepository.deleteById(id);
        return String.format("Department with id %s deleted successfully", id);
    }

    private DepartmentResponseDTO toDTO(Department department) {
        return DepartmentResponseDTO.builder()
                .id(department.getId())
                .name(department.getName())
                .email(department.getEmail())
                .phoneNumber(department.getPhoneNumber())
                .build();
    }
}
