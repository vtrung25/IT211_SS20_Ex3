package com.it211_ss20_03.service;

import com.it211_ss20_03.dto.AuthResponse;
import com.it211_ss20_03.dto.LoginRequest;
import com.it211_ss20_03.dto.RefreshTokenRequest;
import com.it211_ss20_03.entity.AppUser;
import com.it211_ss20_03.entity.UserToken;
import com.it211_ss20_03.repository.AppUserRepository;
import com.it211_ss20_03.repository.UserTokenRepository;
import com.it211_ss20_03.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        AppUser user = appUserRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        UserToken userToken = UserToken.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .isRevoked(false)
                .isExpired(false)
                .user(user)
                .build();

        userTokenRepository.save(userToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        UserToken storedToken = userTokenRepository
                .findByRefreshTokenAndIsRevokedFalseAndIsExpiredFalse(request.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Refresh token invalid"));

        String username = jwtService.extractUsername(request.getRefreshToken());

        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String newAccessToken = jwtService.generateAccessToken(user);

        storedToken.setAccessToken(newAccessToken);
        userTokenRepository.save(storedToken);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(storedToken.getRefreshToken())
                .build();
    }

    public void logout(String accessToken) {
        String username = jwtService.extractUsername(accessToken);

        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userTokenRepository.findAllByUserAndIsRevokedFalseAndIsExpiredFalse(user)
                .stream()
                .peek(token -> {
                    token.setIsRevoked(true);
                    token.setIsExpired(true);
                })
                .forEach(userTokenRepository::save);

        SecurityContextHolder.clearContext();
    }
}