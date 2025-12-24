package com.parihara.parihara.mapper;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.enums.Status;
import com.parihara.parihara.model.Complaint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Complaint Mapper Test")
class ComplaintMapperTest {

    private ComplaintMapper complaintMapper;

    @BeforeEach
    void setUp() {
        complaintMapper = new ComplaintMapper();
    }

    @Test
    void shouldMapAllFieldsFromRequestDtoToEntity() {
        ComplaintRequestDTO dto = new ComplaintRequestDTO(
                "",
                "Water Leakage",
                "Delhi",
                "Pipe broken near street",
                "",
                "Water",
                Status.SUBMITTED,
                null
        );
        Complaint complaint = complaintMapper.toEntity(dto);

        assertNotNull(complaint);
        assertEquals(dto.getTitle(), complaint.getTitle());
        assertEquals(dto.getDescription(), complaint.getDescription());
        assertEquals(dto.getLocation(), complaint.getLocation());
        assertEquals(dto.getStatus(), complaint.getStatus());
        assertEquals(dto.getUserId(), complaint.getUserId());
        assertEquals(dto.getCategoryName(), complaint.getCategoryName());
    }

    @Test
    void shouldThrowExceptionWhenRequestDtoIsNull() {
        NullPointerException exception =
                assertThrows(NullPointerException.class,
                        () -> complaintMapper.toEntity(null));

        assertEquals("ComplaintRequestDTO must not be null", exception.getMessage());
    }

    @Test
    void shouldMapAllFieldsFromEntityToResponseDto() {
        Complaint complaint = new Complaint();
        complaint.setComplaintId("CI-1001");
        complaint.setTitle("Road Damage");
        complaint.setDescription("Large pothole near junction");
        complaint.setCategoryName("Road");
        complaint.setImageUrl("image.png");
        complaint.setLocation("Mumbai");

        ComplaintResponseDTO responseDTO = complaintMapper.toDTO(complaint);

        assertNotNull(responseDTO);
        assertEquals(complaint.getComplaintId(), responseDTO.getComplaintId());
        assertEquals(complaint.getTitle(), responseDTO.getTitle());
        assertEquals(complaint.getDescription(), responseDTO.getDescription());
        assertEquals(complaint.getCategoryName(), responseDTO.getCategoryName());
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
                null
        );

        Complaint complaint = complaintMapper.toEntity(dto);

        assertNotNull(complaint);
        assertNull(complaint.getTitle());
        assertNull(complaint.getDescription());
        assertNull(complaint.getLocation());
        assertNull(complaint.getStatus());
        assertNull(complaint.getUserId());
        assertNull(complaint.getCategoryName());
    }

}