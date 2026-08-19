package com.enterprise.order.service.impl;

import com.enterprise.order.domain.RefreshToken;
import com.enterprise.order.domain.UserAccount;
import com.enterprise.order.dto.AuthRequest;
import com.enterprise.order.dto.AuthResponse;
import com.enterprise.order.exception.BadRequestException;
import com.enterprise.order.repository.RefreshTokenRepository;
import com.enterprise.order.repository.UserAccountRepository;
import com.enterprise.order.security.JwtService;
import com.enterprise.order.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final UserAccountRepository userAccountRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthServiceImpl(AuthenticationManager authenticationManager, JwtService jwtService,
                           UserDetailsService userDetailsService, UserAccountRepository userAccountRepository,
                           RefreshTokenRepository refreshTokenRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.userAccountRepository = userAccountRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    public AuthResponse login(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        UserAccount account = userAccountRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(new java.util.function.Supplier<BadRequestException>() {
                    @Override
                    public BadRequestException get() {
                        return new BadRequestException("Invalid account state");
                    }
                });
        refreshTokenRepository.deleteByUserId(account.getId());
        RefreshToken row = new RefreshToken();
        row.setToken(refreshToken);
        row.setUserId(account.getId());
        row.setExpiresAt(OffsetDateTime.now().plusDays(7));
        refreshTokenRepository.save(row);

        return new AuthResponse(accessToken, refreshToken);
    }

    @Override
    public AuthResponse refresh(String refreshToken) {
        RefreshToken token = refreshTokenRepository.findByToken(refreshToken).orElseThrow(new java.util.function.Supplier<BadRequestException>() {
            @Override
            public BadRequestException get() {
                return new BadRequestException("Refresh token not found");
            }
        });
        if (token.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new BadRequestException("Refresh token expired");
        }
        String username = jwtService.extractUsername(refreshToken);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        return new AuthResponse(jwtService.generateAccessToken(userDetails), refreshToken);
    }
}
