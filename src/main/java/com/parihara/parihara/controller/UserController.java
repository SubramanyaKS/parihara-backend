package com.parihara.parihara.controller;

import com.parihara.parihara.dto.AuthRequestDTO;
import com.parihara.parihara.dto.AuthResponseDTO;
import com.parihara.parihara.dto.ChangePasswordDTO;
import com.parihara.parihara.dto.OfficerCreateRequestDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.RefreshTokenRequestDTO;
import com.parihara.parihara.dto.UserProfileUpdateDTO;
import com.parihara.parihara.dto.UserRequestDTO;
import com.parihara.parihara.dto.UserResponseDTO;
import com.parihara.parihara.dto.UserRoleUpdateDTO;
import com.parihara.parihara.dto.UserStatusUpdateDTO;
import com.parihara.parihara.enums.UserRole;
import com.parihara.parihara.model.AuthenticatedUser;
import com.parihara.parihara.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth/users")
public class UserController {

    private final UserService service;

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/admin/all")
    public ResponseEntity<PaginatedResponse<UserResponseDTO>> getAllUsers(
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "5") int pageSize,
            @RequestParam(required = false, defaultValue = "userName") String sortBy,
            @RequestParam(required = false, defaultValue = "ASC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        int zeroBasedPageNo = Math.max(pageNo - 1, 0);
        PaginatedResponse<UserResponseDTO> response = service.getAllUsers(PageRequest.of(zeroBasedPageNo, pageSize, sort));
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/admin/officers")
    public ResponseEntity<UserResponseDTO> createOfficer(@Valid @RequestBody OfficerCreateRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createOfficer(request));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/admin/{id}/role")
    public ResponseEntity<UserResponseDTO> updateUserRole(
            @PathVariable UUID id,
            @Valid @RequestBody UserRoleUpdateDTO request) {
        return ResponseEntity.ok(service.updateUserRole(id, request.getRole()));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/admin/{id}/status")
    public ResponseEntity<UserResponseDTO> updateUserStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UserStatusUpdateDTO request) {
        return ResponseEntity.ok(service.updateUserStatus(id, request.getEnabled()));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.getUserById(currentUser.getUserId()));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponseDTO> updateCurrentUser(
            @Valid @RequestBody UserProfileUpdateDTO updateDTO,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.updateProfile(currentUser.getUserId(), updateDTO));
    }

    @PostMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserResponseDTO> updateAvatar(
            @RequestPart("image") MultipartFile image,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.updateAvatar(currentUser.getUserId(), image));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @Valid @RequestBody ChangePasswordDTO dto,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        service.changePassword(currentUser.getUserId(), dto);
        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        enforceSelfOrAdmin(id, currentUser);
        return ResponseEntity.ok(service.getUserById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        enforceSelfOrAdmin(id, currentUser);
        service.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> addUser(@Valid @RequestBody UserRequestDTO userRequestDTO) {
        UserResponseDTO created = service.addUser(userRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO authRequestDTO) {
        AuthResponseDTO authResponse = service.authenticate(authRequestDTO);
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(@Valid @RequestBody RefreshTokenRequestDTO request) {
        AuthResponseDTO authResponse = service.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@Valid @RequestBody RefreshTokenRequestDTO request) {
        service.logout(request.getRefreshToken());
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Map<String, String>> logoutAll(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        service.logoutAll(currentUser.getUserId());
        return ResponseEntity.ok(Map.of("message", "Logged out from all devices successfully"));
    }

    private void enforceSelfOrAdmin(UUID targetUserId, AuthenticatedUser currentUser) {
        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN;
        if (!isAdmin && !currentUser.getUserId().equals(targetUserId)) {
            throw new AccessDeniedException("You do not have permission to access this user");
        }
    }
}
