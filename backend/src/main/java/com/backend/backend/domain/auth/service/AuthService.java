package com.backend.backend.domain.auth.service;

import com.backend.backend.domain.auth.dto.*;
import com.backend.backend.domain.auth.entity.Account;
import com.backend.backend.domain.auth.mapper.AccountMapper;
import com.backend.backend.global.config.JwtTokenUtil;
import com.backend.backend.global.config.RedisConfig;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AccountMapper accountMapper;
    private final JwtTokenUtil jwtTokenUtil;
    private final RedisConfig redisTemplate;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.token.access-expiration}")
    private Long accessExpiration;

    @Value("${jwt.token.refresh-expiration}")
    private Long refreshExpiration;

    private static final String REFRESH_TOKEN_PREFIX = "RT:";

    public LoginResponse login(LoginRequest request) {
        Account account = accountMapper.findByEmail(request.getEmail());
        System.out.println(account);

        if (account == null) {
            throw new IllegalArgumentException("존재하지 않는 이메일입니다");
        }

        if (!passwordEncoder.matches(request.getPassword(), account.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다");
        }

        String accessToken = jwtTokenUtil.createToken(String.valueOf(account.getId()), accessExpiration);
        String refreshToken = jwtTokenUtil.createReFreshToken(account.getEmail(), refreshExpiration);

        redisTemplate.redisTemplate().opsForValue().set(
                REFRESH_TOKEN_PREFIX + account.getId(),
                refreshToken,
                refreshExpiration,
                TimeUnit.MILLISECONDS
        );

        return LoginResponse.builder()
                .accessToken(accessToken)
                .build();
    }

    public TokenResponse refreshToken(HttpServletRequest request) {
        String accessToken = jwtTokenUtil.resolveAccessToken(request);
        String userId = jwtTokenUtil.getclaims(accessToken).getSubject();
        String key = REFRESH_TOKEN_PREFIX + userId;
        if (Boolean.FALSE.equals( redisTemplate.redisTemplate().hasKey(key))) {
            throw new IllegalArgumentException("만료되었습니다.");
        }
        String token = jwtTokenUtil.createToken(userId, 1000 * 60 * 60L);
        return new TokenResponse(token);
    }

    public void logout(HttpServletRequest request) {
        String accessToken = jwtTokenUtil.resolveAccessToken(request);
        String userId = jwtTokenUtil.getclaims(accessToken).getSubject();
        redisTemplate.redisTemplate().delete(REFRESH_TOKEN_PREFIX + userId);
    }

    @Transactional
    public void changePassword(HttpServletRequest request, PasswordChangeRequest change) {
        String accessToken = jwtTokenUtil.resolveAccessToken(request);

        String userId = jwtTokenUtil.getclaims(accessToken).getSubject();
        Long id = Long.parseLong(userId);
        Account account = accountMapper.findById(id);

        if (account == null) {
            throw new IllegalArgumentException("존재하지 않는 사용자입니다");
        }

        if (!passwordEncoder.matches(change.getCurrentPassword(), account.getPassword())) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다");
        }

        String encodedNewPassword = passwordEncoder.encode(change.getNewPassword());
        accountMapper.updatePassword(id, encodedNewPassword);
    }

    @Transactional
    public void resetPassword(PasswordResetRequest request) {
        Account account = accountMapper.findByEmail(request.getEmail());
        if (account == null) {
            throw new IllegalArgumentException("존재하지 않는 이메일입니다");
        }

        String encodedNewPassword = passwordEncoder.encode(request.getNewPassword());
        accountMapper.updatePassword(account.getId(), encodedNewPassword);
    }

    @Transactional
    public void deleteAccount(HttpServletRequest request) {
        String accessToken = jwtTokenUtil.resolveAccessToken(request);
        String userId = jwtTokenUtil.getclaims(accessToken).getSubject();
        Long id = Long.parseLong(userId);
        Account account = accountMapper.findById(id);


        if (account == null) {
            throw new IllegalArgumentException("존재하지 않는 사용자입니다");
        }

        redisTemplate.redisTemplate().delete(REFRESH_TOKEN_PREFIX + userId);
        accountMapper.delete(id);
    }
}
