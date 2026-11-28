package com.parihara.parihara.service.impl;

import com.parihara.parihara.model.RefreshToken;
import com.parihara.parihara.model.Users;
import com.parihara.parihara.repository.RefreshTokenRepository;
import com.parihara.parihara.service.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Refresh Token Service Implementation Test")
class RefreshTokenServiceImplTest {

    @InjectMocks
    private RefreshTokenServiceImpl refreshTokenService;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private Users user;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(refreshTokenService, "refreshExpirationMs", 2592000000L);
        user = new Users();
        user.setUserId(UUID.randomUUID());
        user.setUserName("citizen1");
    }

    @Test
    void createRefreshTokenSavesHashedTokenAndReturnsRawToken() {
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        String rawToken = refreshTokenService.createRefreshToken(user);

        assertNotNull(rawToken);
        assertFalse(rawToken.isBlank());

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        RefreshToken saved = captor.getValue();

        assertEquals(user, saved.getUser());
        assertFalse(saved.isRevoked());
        assertNotEquals(rawToken, saved.getTokenHash());
        assertEquals(64, saved.getTokenHash().length()); // SHA-256 hex length
        assertTrue(saved.getExpiresAt().isAfter(Instant.now()));
    }

    @Test
    void rotateRefreshTokenRevokesOldAndIssuesNew() {
        RefreshToken existing = RefreshToken.builder()
                .id(UUID.randomUUID())
                .user(user)
                .tokenHash("hashed")
                .expiresAt(Instant.now().plusSeconds(3600))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(existing));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(inv -> inv.getArgument(0));

        RefreshTokenService.RotationResult result = refreshTokenService.rotateRefreshToken("raw-token-1");

        assertTrue(existing.isRevoked());
        assertEquals(user, result.user());
        assertNotNull(result.newRawRefreshToken());
        verify(refreshTokenRepository, times(2)).save(any(RefreshToken.class));
    }

    @Test
    void rotateRevokedTokenTriggersReuseDetectionAndRevokesAllUserSessions() {
        RefreshToken revoked = RefreshToken.builder()
                .id(UUID.randomUUID())
                .user(user)
                .tokenHash("hashed")
                .expiresAt(Instant.now().plusSeconds(3600))
                .revoked(true)
                .build();

        when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(revoked));

        assertThrows(BadCredentialsException.class, () -> refreshTokenService.rotateRefreshToken("reused-token"));
        verify(refreshTokenRepository).revokeAllActiveByUserId(user.getUserId());
    }

    @Test
    void rotateExpiredTokenThrowsUnauthorized() {
        RefreshToken expired = RefreshToken.builder()
                .id(UUID.randomUUID())
                .user(user)
                .tokenHash("hashed")
                .expiresAt(Instant.now().minusSeconds(10))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(expired));

        assertThrows(BadCredentialsException.class, () -> refreshTokenService.rotateRefreshToken("expired-token"));
        assertTrue(expired.isRevoked());
    }
}
