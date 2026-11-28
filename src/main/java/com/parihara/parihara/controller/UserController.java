package com.parihara.parihara.controller;

import com.parihara.parihara.dto.AuthRequestDTO;
import com.parihara.parihara.dto.AuthResponseDTO;
import com.parihara.parihara.dto.PaginatedResponse;
import com.parihara.parihara.dto.RefreshTokenRequestDTO;
import com.parihara.parihara.dto.UserRequestDTO;
import com.parihara.parihara.dto.UserResponseDTO;
import com.parihara.parihara.enums.UserRole;
import com.parihara.parihara.model.AuthenticatedUser;
import com.parihara.parihara.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@CrossOrigin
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

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(service.getUserById(currentUser.getUserId()));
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
