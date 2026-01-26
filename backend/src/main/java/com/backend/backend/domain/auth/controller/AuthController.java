package com.backend.backend.domain.auth.controller;

import com.backend.backend.domain.auth.dto.MessageResponse;
import com.backend.backend.domain.auth.dto.SendCodeRequest;
import com.backend.backend.domain.auth.dto.VerifyCodeRequest;
import com.backend.backend.domain.auth.dto.VerifyCodeResponse;
import com.backend.backend.domain.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/sendcode")
    public ResponseEntity<MessageResponse> sendCode(@Valid @RequestBody SendCodeRequest request) {
        authService.sendCode(request);
        return ResponseEntity.ok(MessageResponse.builder()
                .message("인증번호 발송 성공")
                .build());
    }

    @PostMapping("/verifycode")
    public ResponseEntity<VerifyCodeResponse> verifyCode(@Valid @RequestBody VerifyCodeRequest request) {
        String verificationToken = authService.verifyCode(request);
        return ResponseEntity.ok(VerifyCodeResponse.builder()
                .verificationToken(verificationToken)
                .build());
    }
}
