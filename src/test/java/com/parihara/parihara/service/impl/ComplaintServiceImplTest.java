package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.exceptions.ComplaintExceptions;
import com.parihara.parihara.mapper.ComplaintMapper;
import com.parihara.parihara.model.Category;
import com.parihara.parihara.model.Complaint;
import com.parihara.parihara.model.Users;
import com.parihara.parihara.repository.CategoryRepository;
import com.parihara.parihara.repository.ComplaintRepository;
import com.parihara.parihara.util.ComplaintUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Complaint Service Implementation Test")
class ComplaintServiceImplTest {

    private static final String CATEGORY_WATER = "Water";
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
    private ComplaintRequestDTO dto;
    private Complaint complaint;
    private Category category;
    private Users user;

    @BeforeEach
    void setUp() {
        UUID userId = UUID.randomUUID();
        dto = new ComplaintRequestDTO();
        dto.setTitle("Water Leakage");
        dto.setLocation("Delhi");
        dto.setDescription("Pipe broken");
        dto.setUserId(userId);
        dto.setCategoryId(UUID.randomUUID());

        user = new Users();
        user.setUserId(userId);
        
        complaint = new Complaint();
        category = new Category();
        category.setName(CATEGORY_WATER);
    }

    @Test
    void raiseComplaintSuccessWithImage() throws IOException {

        when(complaintMapper.toEntity(dto, user, category)).thenReturn(complaint);
        when(categoryRepository.findByName(CATEGORY_WATER)).thenReturn(category);
        when(util.generateId()).thenReturn("CMP123");
        when(cloudinaryServiceImpl.uploadFile(images))
                .thenReturn("http://image.url");
        String result = complaintService.raiseComplaint(dto, images);
        assertEquals("Complaint Raised Successfully", result);
        assertNotNull(complaint.getComplaintId());
        assertEquals("http://image.url", complaint.getImageUrl());
        verify(repo).save(complaint);
        verify(cloudinaryServiceImpl).uploadFile(images);
    }

    @Test
    void raiseComplaintSuccessWithoutImage() throws IOException {
        when(complaintMapper.toEntity(dto, user, category)).thenReturn(complaint);
        when(categoryRepository.findByName("Water")).thenReturn(category);
        String result = complaintService.raiseComplaint(dto, null);
        assertEquals("Complaint Raised Successfully", result);
        assertNull(complaint.getComplaintId());
        assertNull(complaint.getImageUrl());
        verify(repo).save(complaint);
        verify(cloudinaryServiceImpl, never()).uploadFile(any());
    }

    @Test
    void raiseComplaintCategoryNotFound() {
        when(complaintMapper.toEntity(dto, user, category)).thenReturn(complaint);
        when(categoryRepository.findByName("Water")).thenReturn(null);
        ComplaintExceptions exception = assertThrows(
                ComplaintExceptions.class,
                () -> complaintService.raiseComplaint(dto, images)
        );

        assertEquals("Category not found", exception.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void raiseComplaintUnexpectedException() {
        when(complaintMapper.toEntity(dto, user, category)).thenThrow(new RuntimeException("DB error"));
        ComplaintExceptions exception = assertThrows(
                ComplaintExceptions.class,
                () -> complaintService.raiseComplaint(dto, images)
        );

        assertEquals("Something went wrong", exception.getMessage());
    }


}