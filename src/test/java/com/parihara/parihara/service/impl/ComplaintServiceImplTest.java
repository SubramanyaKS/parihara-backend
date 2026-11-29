package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.ComplaintCommentResponseDTO;
import com.parihara.parihara.dto.ComplaintFeedbackDTO;
import com.parihara.parihara.dto.ComplaintRequestDTO;
import com.parihara.parihara.dto.ComplaintResponseDTO;
import com.parihara.parihara.dto.UpvoteResponseDTO;
import com.parihara.parihara.enums.Status;
import com.parihara.parihara.enums.UserRole;
import com.parihara.parihara.exceptions.ComplaintExceptions;
import com.parihara.parihara.mapper.ComplaintMapper;
import com.parihara.parihara.model.Category;
import com.parihara.parihara.model.Complaint;
import com.parihara.parihara.model.ComplaintComment;
import com.parihara.parihara.model.ComplaintStatusHistory;
import com.parihara.parihara.model.ComplaintUpvote;
import com.parihara.parihara.model.Users;
import com.parihara.parihara.repository.CategoryRepository;
import com.parihara.parihara.repository.ComplaintCommentRepository;
import com.parihara.parihara.repository.ComplaintRepository;
import com.parihara.parihara.repository.ComplaintStatusHistoryRepository;
import com.parihara.parihara.repository.ComplaintUpvoteRepository;
import com.parihara.parihara.repository.UserRepository;
import com.parihara.parihara.repository.WardRepository;
import com.parihara.parihara.service.FileStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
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
    private ComplaintUpvoteRepository upvoteRepository;
    @Mock
    private ComplaintCommentRepository commentRepository;
    @Mock
    private ComplaintStatusHistoryRepository statusHistoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private WardRepository wardRepository;
    @Mock
    private ComplaintMapper complaintMapper;
    @Mock
    private FileStorageService fileStorageService;
    @Mock
    private MultipartFile images;

    private UUID userId;
    private UUID categoryId;
    private UUID complaintId;
    private ComplaintRequestDTO dto;
    private Complaint complaint;
    private ComplaintResponseDTO responseDTO;
    private Category category;
    private Users user;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        categoryId = UUID.randomUUID();
        complaintId = UUID.randomUUID();

        dto = new ComplaintRequestDTO();
        dto.setTitle("Water Leakage");
        dto.setLocation("Delhi");
        dto.setDescription("Pipe broken near main road");
        dto.setCategoryId(categoryId);

        user = new Users();
        user.setUserId(userId);
        user.setUserName("citizen1");

        category = new Category();
        category.setCategoryId(categoryId);
        category.setName(CATEGORY_WATER);

        complaint = new Complaint();
        complaint.setComplaintId(complaintId);
        complaint.setTitle(dto.getTitle());
        complaint.setUser(user);
        complaint.setCategory(category);

        responseDTO = ComplaintResponseDTO.builder()
                .complaintId(complaintId)
                .title(dto.getTitle())
                .categoryName(CATEGORY_WATER)
                .userId(userId)
                .build();
    }

    @Test
    void raiseComplaintSuccessWithImage() throws IOException {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(complaintMapper.toEntity(dto, user, category)).thenReturn(complaint);
        when(images.isEmpty()).thenReturn(false);
        when(images.getContentType()).thenReturn("image/jpeg");
        when(fileStorageService.uploadFile(images)).thenReturn("https://image.url/photo.jpg");
        when(repo.save(complaint)).thenReturn(complaint);
        when(complaintMapper.toDTO(complaint, false)).thenReturn(responseDTO);

        ComplaintResponseDTO result = complaintService.raiseComplaint(dto, images, userId);

        assertNotNull(result);
        assertEquals(complaintId, result.getComplaintId());
        assertEquals("https://image.url/photo.jpg", complaint.getImageUrl());
        assertNotNull(complaint.getSlaDeadline());
        verify(repo).save(complaint);
        verify(fileStorageService).uploadFile(images);
    }

    @Test
    void raiseComplaintSuccessWithoutImage() throws IOException {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(complaintMapper.toEntity(dto, user, category)).thenReturn(complaint);
        when(repo.save(complaint)).thenReturn(complaint);
        when(complaintMapper.toDTO(complaint, false)).thenReturn(responseDTO);

        ComplaintResponseDTO result = complaintService.raiseComplaint(dto, null, userId);

        assertNotNull(result);
        assertNull(complaint.getImageUrl());
        assertNotNull(complaint.getSlaDeadline());
        verify(repo).save(complaint);
        verify(fileStorageService, never()).uploadFile(any());
    }

    @Test
    void raiseComplaintCategoryNotFound() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        ComplaintExceptions exception = assertThrows(
                ComplaintExceptions.class,
                () -> complaintService.raiseComplaint(dto, images, userId)
        );

        assertEquals("Category not found", exception.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void getComplaintByUserIdReturnsEmptyListWhenNoneFound() {
        when(repo.findByUser_UserId(userId)).thenReturn(Collections.emptyList());

        List<ComplaintResponseDTO> result = complaintService.getComplaintByUserId(userId, userId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void withdrawComplaintDeniesOtherUser() {
        UUID otherUserId = UUID.randomUUID();
        when(repo.findById(complaintId)).thenReturn(Optional.of(complaint));

        assertThrows(
                AccessDeniedException.class,
                () -> complaintService.withdrawComplaint(complaintId.toString(), otherUserId, false)
        );
        verify(repo, never()).delete(any(Complaint.class));
    }

    @Test
    void updateComplaintStatusSetsResolvedAtWhenResolved() {
        when(repo.findById(complaintId)).thenReturn(Optional.of(complaint));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(repo.save(complaint)).thenReturn(complaint);
        when(complaintMapper.toDTO(complaint, false)).thenReturn(responseDTO);

        complaintService.updateComplaintStatus(complaintId.toString(), Status.RESOLVED, userId);

        assertEquals(Status.RESOLVED, complaint.getStatus());
        assertNotNull(complaint.getResolvedAt());
        verify(repo).save(complaint);
        verify(statusHistoryRepository).save(any(ComplaintStatusHistory.class));
    }

    @Test
    void assignOfficerAssignsAndRecordsHistory() {
        UUID officerId = UUID.randomUUID();
        Users officer = Users.builder().userId(officerId).userName("officer1").role(UserRole.OFFICER).build();
        UUID adminId = UUID.randomUUID();
        Users admin = Users.builder().userId(adminId).userName("admin1").role(UserRole.ADMIN).build();
        complaint.setStatus(Status.SUBMITTED);

        when(repo.findById(complaintId)).thenReturn(Optional.of(complaint));
        when(userRepository.findById(officerId)).thenReturn(Optional.of(officer));
        when(userRepository.findById(adminId)).thenReturn(Optional.of(admin));
        when(repo.save(complaint)).thenReturn(complaint);
        when(complaintMapper.toDTO(complaint, false)).thenReturn(responseDTO);

        complaintService.assignOfficer(complaintId.toString(), officerId, "Urgent fix", adminId);

        assertEquals(officer, complaint.getAssignedOfficer());
        assertEquals(Status.ASSIGNED, complaint.getStatus());
        verify(statusHistoryRepository).save(any(ComplaintStatusHistory.class));
    }

    @Test
    void resolveComplaintUploadsProofAndMarksResolved() throws IOException {
        when(repo.findById(complaintId)).thenReturn(Optional.of(complaint));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(images.isEmpty()).thenReturn(false);
        when(images.getContentType()).thenReturn("image/png");
        when(fileStorageService.uploadFile(images)).thenReturn("https://res.cloudinary.com/proof.png");
        when(repo.save(complaint)).thenReturn(complaint);
        when(complaintMapper.toDTO(complaint, false)).thenReturn(responseDTO);

        complaintService.resolveComplaint(complaintId.toString(), "Pipe replaced", images, userId);

        assertEquals(Status.RESOLVED, complaint.getStatus());
        assertEquals("https://res.cloudinary.com/proof.png", complaint.getResolutionImageUrl());
        assertEquals("Pipe replaced", complaint.getResolutionNote());
        assertNotNull(complaint.getResolvedAt());
        verify(statusHistoryRepository).save(any(ComplaintStatusHistory.class));
    }

    @Test
    void addCommentSavesAndReturnsDTO() {
        ComplaintComment savedComment = ComplaintComment.builder()
                .commentId(UUID.randomUUID())
                .complaint(complaint)
                .author(user)
                .message("Team is on the way")
                .build();
        when(repo.findById(complaintId)).thenReturn(Optional.of(complaint));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(commentRepository.save(any(ComplaintComment.class))).thenReturn(savedComment);

        ComplaintCommentResponseDTO dtoResult = complaintService.addComment(complaintId.toString(), "Team is on the way", userId);

        assertEquals("Team is on the way", dtoResult.getMessage());
        assertEquals(userId, dtoResult.getAuthorId());
    }

    @Test
    void submitFeedbackRequiresResolvedStatusAndOwner() {
        complaint.setStatus(Status.RESOLVED);
        when(repo.findById(complaintId)).thenReturn(Optional.of(complaint));
        when(repo.save(complaint)).thenReturn(complaint);
        when(upvoteRepository.existsByComplaint_ComplaintIdAndUser_UserId(complaintId, userId)).thenReturn(false);
        when(complaintMapper.toDTO(complaint, false)).thenReturn(responseDTO);

        complaintService.submitFeedback(complaintId.toString(), new ComplaintFeedbackDTO(5, "Great job"), userId);

        assertEquals(5, complaint.getRating());
        assertEquals("Great job", complaint.getFeedback());
    }

    @Test
    void reopenComplaintResetsStatusToSubmitted() {
        complaint.setStatus(Status.RESOLVED);
        when(repo.findById(complaintId)).thenReturn(Optional.of(complaint));
        when(repo.save(complaint)).thenReturn(complaint);
        when(upvoteRepository.existsByComplaint_ComplaintIdAndUser_UserId(complaintId, userId)).thenReturn(false);
        when(complaintMapper.toDTO(complaint, false)).thenReturn(responseDTO);

        complaintService.reopenComplaint(complaintId.toString(), userId);

        assertEquals(Status.SUBMITTED, complaint.getStatus());
        assertNull(complaint.getResolvedAt());
        assertNotNull(complaint.getSlaDeadline());
    }

    @Test
    void toggleUpvoteAddsAndRemovesUpvote() {
        complaint.setUpvoteCount(0);
        when(repo.findById(complaintId)).thenReturn(Optional.of(complaint));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(upvoteRepository.findByComplaint_ComplaintIdAndUser_UserId(complaintId, userId))
                .thenReturn(Optional.empty());
        when(repo.save(complaint)).thenReturn(complaint);

        UpvoteResponseDTO added = complaintService.toggleUpvote(complaintId.toString(), userId);
        assertTrue(added.isUpvoted());
        assertEquals(1, added.getUpvoteCount());

        ComplaintUpvote existing = ComplaintUpvote.builder().complaint(complaint).user(user).build();
        when(upvoteRepository.findByComplaint_ComplaintIdAndUser_UserId(complaintId, userId))
                .thenReturn(Optional.of(existing));

        UpvoteResponseDTO removed = complaintService.toggleUpvote(complaintId.toString(), userId);
        assertFalse(removed.isUpvoted());
        assertEquals(0, removed.getUpvoteCount());
        verify(upvoteRepository).delete(existing);
    }
}