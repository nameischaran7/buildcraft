package com.buildcraft.user.security;
import com.buildcraft.user.dto.AuthResponse;
import com.buildcraft.user.entity.RefreshToken;
import com.buildcraft.user.entity.User;
import com.buildcraft.user.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.beans.Transient;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,JwtService jwtService){
        this.refreshTokenRepository=refreshTokenRepository;
        this.jwtService=jwtService;
    }
    private final SecureRandom secureRandom=new SecureRandom();
    public byte[] generateRandomBytes() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return bytes;
    }
    public String generateToken() {
        byte[] bytes = generateRandomBytes();
        return HexFormat.of().formatHex(bytes);
    }
    public String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
    public String createRefreshToken(User user){
        String token= generateToken();
        String hashedToken= hashToken(token);
        RefreshToken refreshToken=new RefreshToken();
        refreshToken.setToken(hashedToken);
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plus(7, ChronoUnit.DAYS));
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);
        return token;
    }
    public RefreshToken validateToken(String receivedToken){
        String hashedToken = hashToken(receivedToken);
        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(hashedToken)
                .orElseThrow(() -> new RuntimeException("Invalid Token"));
        Instant instant=Instant.now();
        if (!refreshToken.getExpiryDate().isAfter(instant)) {
            throw new RuntimeException("Refresh token expired");
        }
        if(refreshToken.isRevoked()) throw new RuntimeException("Refresh token revoked");
        return refreshToken;
    }
    public void revokeToken(RefreshToken refreshToken){
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public AuthResponse refresh(String receivedToken){
        RefreshToken refreshToken=validateToken(receivedToken);
        User user=refreshToken.getUser();
        String accessToken=jwtService.generateToken(user);
        revokeToken(refreshToken);
        String newRefreshToken=createRefreshToken(user);
        return new AuthResponse(accessToken,newRefreshToken);
    }
}
