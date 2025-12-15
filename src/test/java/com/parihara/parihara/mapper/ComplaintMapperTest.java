package com.parihara.parihara.mapper;

import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.enums.Status;
import com.parihara.parihara.model.Complaint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

class ComplaintMapperTest {

    private ComplaintMapper complaintMapper;

    @BeforeEach
    void setUp() {
        complaintMapper = new ComplaintMapper();
    }

    @Test
    public void shouldMapComplaintDTOToComplaint() {
        ComplaintRequestDTO dto = new ComplaintRequestDTO(null, "Test Title", "Delhi", "Test Description", "Water Issue", null);
        Complaint complaint = complaintMapper.toEntity(dto);
        assertEquals(dto.getTitle(), complaint.getTitle());
    }

    @Test
    public void shouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> complaintMapper.toEntity(null));
    }

    @Test
    public void shouldMapComplaintToComplaintDTO() {
        Complaint complaint = new Complaint("CI-1234", "Test Description", "Test Title", Status.SUBMITTED, "Test location", "US-1223", "Water ISSUE", "", null);
        ComplaintResponseDTO complaintResponseDTO = complaintMapper.toDTO(complaint);
        assertEquals(complaint.getTitle(), complaintResponseDTO.getTitle());
    }

}