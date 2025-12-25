package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.exceptions.ComplaintExceptions;
import com.parihara.parihara.mapper.ComplaintMapper;
import com.parihara.parihara.model.Category;
import com.parihara.parihara.model.Complaint;
import com.parihara.parihara.repository.CategoryRepository;
import com.parihara.parihara.repository.ComplaintRepository;
import com.parihara.parihara.util.ComplaintUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Complaint Service Implementation Test")
class ComplaintServiceImplTest {

    @InjectMocks
    private ComplaintServiceImpl complaintService;

    @Mock
    private ComplaintRepository repo;

    @Mock
    private ComplaintUtil util;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ComplaintMapper complaintMapper;

    @Mock
    private CloudinaryServiceImpl cloudinaryServiceImpl;

    @Mock
    private MultipartFile images;

    private static final String CATEGORY_WATER = "Water";

    private ComplaintRequestDTO dto;
    private Complaint complaint;
    private Category category;

    @BeforeEach
    void setUp() {
        dto = new ComplaintRequestDTO();
        dto.setCategoryName(CATEGORY_WATER);

        complaint = new Complaint();
        category = new Category();
        category.setName(CATEGORY_WATER);
    }

    @Test
    void raiseComplaintSuccessWithImage() throws IOException {
        // Arrange
        when(complaintMapper.toEntity(dto)).thenReturn(complaint);
        when(categoryRepository.findByName(CATEGORY_WATER)).thenReturn(category);
        when(util.generateId()).thenReturn("CMP123");
        when(cloudinaryServiceImpl.uploadFile(images)).thenReturn("http://image.url");

        // Act
        String result = complaintService.raiseComplaint(dto, images);

        // Assert
        assertEquals("Complaint Raised Successfully", result);
        assertNotNull(complaint.getComplaintId());
        assertEquals("http://image.url", complaint.getImageUrl());

        verify(repo).save(complaint);
        verify(cloudinaryServiceImpl).uploadFile(images);
    }

    @Test
    void raiseComplaintSuccessWithoutImage() throws IOException {
        // Arrange
        when(complaintMapper.toEntity(dto)).thenReturn(complaint);
        when(categoryRepository.findByName("Water")).thenReturn(category);

        // Act
        String result = complaintService.raiseComplaint(dto, null);

        // Assert
        assertEquals("Complaint Raised Successfully", result);
        assertNull(complaint.getComplaintId());
        assertNull(complaint.getImageUrl());

        verify(repo).save(complaint);
        verify(cloudinaryServiceImpl, never()).uploadFile(any());
    }

    @Test
    void raiseComplaintCategoryNotFound() {
        // Arrange
        when(complaintMapper.toEntity(dto)).thenReturn(complaint);
        when(categoryRepository.findByName("Water")).thenReturn(null);

        // Act & Assert
        ComplaintExceptions exception = assertThrows(
                ComplaintExceptions.class,
                () -> complaintService.raiseComplaint(dto, images)
        );

        assertEquals("Category not found", exception.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void raiseComplaintUnexpectedException() {
        // Arrange
        when(complaintMapper.toEntity(dto)).thenThrow(new RuntimeException("DB error"));

        // Act & Assert
        ComplaintExceptions exception = assertThrows(
                ComplaintExceptions.class,
                () -> complaintService.raiseComplaint(dto, images)
        );

        assertEquals("Something went wrong", exception.getMessage());
    }


}