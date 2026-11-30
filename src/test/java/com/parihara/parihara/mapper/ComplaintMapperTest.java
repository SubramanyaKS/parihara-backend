package com.parihara.parihara.mapper;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.enums.Status;
import com.parihara.parihara.model.Category;
import com.parihara.parihara.model.Complaint;
import com.parihara.parihara.model.Users;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

@DisplayName("Complaint Mapper Test")
class ComplaintMapperTest {

    private ComplaintMapper complaintMapper;

    @BeforeEach
    void setUp() {
        complaintMapper = new ComplaintMapper();
    }

    @Test
    void shouldMapAllFieldsFromRequestDtoToEntity() {
        UUID userId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        ComplaintRequestDTO dto = new ComplaintRequestDTO(
                "Water Leakage",
                "Delhi",
                28.6139,
                77.2090,
                "Pipe broken near street",
                userId,
                categoryId,
                null,
                Status.SUBMITTED,
                null
        );
        
        Users user = new Users();
        user.setUserId(userId);
        
        Category category = new Category();
        category.setName("Water");
        
        Complaint complaint = complaintMapper.toEntity(dto, user, category);

        assertNotNull(complaint);
        assertEquals(dto.getTitle(), complaint.getTitle());
        assertEquals(dto.getDescription(), complaint.getDescription());
        assertEquals(dto.getLocation(), complaint.getLocation());
        assertEquals(dto.getStatus(), complaint.getStatus());
        assertEquals(user, complaint.getUser());
        assertEquals(category, complaint.getCategory());
    }

    @Test
    void shouldThrowExceptionWhenRequestDtoIsNull() {
        NullPointerException exception =
                assertThrows(NullPointerException.class,
                        () -> complaintMapper.toEntity(null, new Users(), new Category()));

        assertEquals("ComplaintRequestDTO must not be null", exception.getMessage());
    }

    @Test
    void shouldMapAllFieldsFromEntityToResponseDto() {
        Category category = new Category();
        category.setName("Road");
        
        Complaint complaint = new Complaint();
        complaint.setComplaintId(UUID.randomUUID());
        complaint.setTitle("Road Damage");
        complaint.setDescription("Large pothole near junction");
        complaint.setCategory(category);
        complaint.setImageUrl("image.png");
        complaint.setLocation("Mumbai");

        ComplaintResponseDTO responseDTO = complaintMapper.toDTO(complaint);

        assertNotNull(responseDTO);
        assertEquals(complaint.getComplaintId(), responseDTO.getComplaintId());
        assertEquals(complaint.getTitle(), responseDTO.getTitle());
        assertEquals(complaint.getDescription(), responseDTO.getDescription());
        assertEquals(category.getName(), responseDTO.getCategoryName());
        assertEquals(complaint.getImageUrl(), responseDTO.getImageUrl());
        assertEquals(complaint.getLocation(), responseDTO.getLocation());
    }

    @Test
    void shouldThrowExceptionWhenComplaintIsNull() {
        // Act & Assert
        NullPointerException exception =
                assertThrows(NullPointerException.class,
                        () -> complaintMapper.toDTO(null));

        assertEquals("Complaint must not be null", exception.getMessage());
    }

    @Test
    void shouldHandleNullFieldsGracefully() {
        ComplaintRequestDTO dto = new ComplaintRequestDTO(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        
        Users user = new Users();
        Category category = new Category();

        Complaint complaint = complaintMapper.toEntity(dto, user, category);

        assertNotNull(complaint);
        assertNull(complaint.getTitle());
        assertNull(complaint.getDescription());
        assertNull(complaint.getLocation());
        assertEquals(user, complaint.getUser());
        assertEquals(category, complaint.getCategory());
    }

}