package com.parihara.parihara.service;

import com.parihara.parihara.model.Users;

import java.util.UUID;

public interface RefreshTokenService {

    record RotationResult(Users user, String newRawRefreshToken) {}

    String createRefreshToken(Users user);

    RotationResult rotateRefreshToken(String rawToken);

    void revokeToken(String rawToken);

    void revokeAllForUser(UUID userId);

    long getRefreshExpirationMs();
}
