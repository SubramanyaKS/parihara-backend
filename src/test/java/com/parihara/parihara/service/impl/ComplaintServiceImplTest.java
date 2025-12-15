package com.parihara.parihara.service.impl;

import com.parihara.parihara.mapper.ComplaintMapper;
import com.parihara.parihara.model.Category;
import com.parihara.parihara.repository.ComplaintRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("Complaint Service Implementation Test")
class ComplaintServiceImplTest {

    @Mock
    private ComplaintRepository repo;
    @Mock
    private ComplaintMapper complaintMapper;
    @Mock
    private CloudinaryServiceImpl cloudinaryServiceImpl;

    @InjectMocks
    private ComplaintServiceImpl complaintServiceImpl;

    private Category testCategory;

    @BeforeEach
    void setUp() {
        this.testCategory = Category.builder().categoryId(1).name("Water Issue").build();

    }

    @Nested
    @DisplayName("Raise Complaint")
    class raiseComplaint {

        @Test
        @DisplayName("Should create the Test with valid complaint request")
        void shouldCreateTheComplaint() {

        }


    }


}