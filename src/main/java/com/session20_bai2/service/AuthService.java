package com.session20_bai2.service;

import com.session20_bai2.config.JwtTokenProvider;
import com.session20_bai2.dto.LoginRequest;
import com.session20_bai2.dto.LoginResponse;
import com.session20_bai2.entity.Account;
import com.session20_bai2.entity.Role;
import com.session20_bai2.entity.TokenSession;
import com.session20_bai2.repository.AccountRepository;
import com.session20_bai2.repository.TokenSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountRepository accountRepository;
    private final TokenSessionRepository tokenSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public LoginResponse login(LoginRequest request) {
        Account account = accountRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Tài khoản hoặc mật khẩu không chính xác!"));

        if (!account.isActive()) {
            throw new RuntimeException("Tài khoản đã bị khóa!");
        }

        if (!passwordEncoder.matches(request.getPassword(), account.getPassword())) {
            throw new RuntimeException("Tài khoản hoặc mật khẩu không chính xác!");
        }

        String refreshToken = jwtTokenProvider.generateRefreshToken(account.getUsername());

        TokenSession session = TokenSession.builder()
                .refreshTokenValue(refreshToken)
                .isRevoked(false)
                .isExpired(false)
                .account(account)
                .build();
        tokenSessionRepository.save(session);

        String accessToken = jwtTokenProvider.generateAccessToken(account, refreshToken);

        List<String> roles = account.getRoles().stream()
                .map(Role::getRoleName)
                .collect(Collectors.toList());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .username(account.getUsername())
                .roles(roles)
                .build();
    }

    public LoginResponse refresh(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new RuntimeException("Refresh Token không hợp lệ hoặc đã hết hạn!");
        }

        TokenSession session = tokenSessionRepository.findByRefreshTokenValue(refreshToken)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phiên làm việc cho token này!"));

        if (session.isRevoked()) {
            throw new RuntimeException("Phiên làm việc đã bị thu hồi!");
        }

        if (session.isExpired()) {
            throw new RuntimeException("Phiên làm việc đã hết hạn!");
        }

        Account account = session.getAccount();
        if (!account.isActive()) {
            throw new RuntimeException("Tài khoản đã bị khóa!");
        }

        String newAccessToken = jwtTokenProvider.generateAccessToken(account, refreshToken);

        List<String> roles = account.getRoles().stream()
                .map(Role::getRoleName)
                .collect(Collectors.toList());

        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .username(account.getUsername())
                .roles(roles)
                .build();
    }

    public void logout(String refreshToken, String authHeader) {
        String tokenToRevoke = refreshToken;

        if (tokenToRevoke == null || tokenToRevoke.trim().isEmpty()) {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String accessToken = authHeader.substring(7);
                if (jwtTokenProvider.validateToken(accessToken)) {
                    tokenToRevoke = jwtTokenProvider.getRefreshTokenFromToken(accessToken);
                }
            }
        }

        if (tokenToRevoke == null || tokenToRevoke.trim().isEmpty()) {
            throw new RuntimeException("Không tìm thấy thông tin token để đăng xuất!");
        }

        final String finalToken = tokenToRevoke;
        TokenSession currentSession = tokenSessionRepository.findByRefreshTokenValue(finalToken)
                .orElseThrow(() -> new RuntimeException("Phiên làm việc không tồn tại!"));

        List<TokenSession> sessions = tokenSessionRepository.findByAccount_Id(currentSession.getAccount().getId());

        sessions.stream()
                .filter(session -> session.getRefreshTokenValue().equals(finalToken))
                .forEach(session -> {
                    session.setRevoked(true);
                    tokenSessionRepository.save(session);
                });
    }
}
