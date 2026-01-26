package com.backend.backend.domain.auth.service;

import com.backend.backend.domain.auth.config.AuthMailProperties;
import com.backend.backend.domain.auth.config.OtpProperties;
import com.backend.backend.domain.auth.dto.SendCodeRequest;
import com.backend.backend.domain.auth.dto.VerifyCodeRequest;
import com.backend.backend.global.exception.CustomException;
import com.backend.backend.global.exception.ErrorCode;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private static final String OTP_KEY_PREFIX = "auth:otp:";
    private static final String VERIFICATION_TOKEN_KEY_PREFIX = "auth:verification-token:";
    private static final String OTP_EMAIL_SUBJECT = "[E202] 이메일 인증번호";

    private final StringRedisTemplate stringRedisTemplate;
    private final JavaMailSender javaMailSender;
    private final OtpProperties otpProperties;
    private final AuthMailProperties authMailProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public void sendCode(SendCodeRequest request) {
        String email = request.getEmail();
        String otp = generateOtp(otpProperties.getLength());
        String otpKey = OTP_KEY_PREFIX + email;

        stringRedisTemplate.delete(otpKey);
        stringRedisTemplate.opsForValue().set(otpKey, otp, otpProperties.getExpire());

        sendOtpEmail(email, otp, otpProperties.getExpire());
    }

    public String verifyCode(VerifyCodeRequest request) {
        String email = request.getEmail();
        String otpKey = OTP_KEY_PREFIX + email;
        String storedOtp = stringRedisTemplate.opsForValue().get(otpKey);

        if (storedOtp == null) {
            throw new CustomException(ErrorCode.OTP_EXPIRED);
        }

        if (!storedOtp.equals(request.getOtp())) {
            throw new CustomException(ErrorCode.OTP_MISMATCH);
        }

        stringRedisTemplate.delete(otpKey);

        String verificationToken = UUID.randomUUID().toString().replace("-", "");
        String verificationKey = VERIFICATION_TOKEN_KEY_PREFIX + email;
        stringRedisTemplate.delete(verificationKey);
        stringRedisTemplate.opsForValue().set(verificationKey, verificationToken, otpProperties.getVerificationTokenExpire());

        return verificationToken;
    }

    private String generateOtp(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(secureRandom.nextInt(10));
        }
        return builder.toString();
    }

    private void sendOtpEmail(String email, String otp, Duration expire) {
        MimeMessage message = javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(email);
            helper.setFrom(authMailProperties.getFrom());
            helper.setSubject(OTP_EMAIL_SUBJECT);
            helper.setText(buildEmailBody(otp, expire), true);
            javaMailSender.send(message);
        } catch (MessagingException e) {
            throw new CustomException(ErrorCode.EMAIL_SEND_FAIL);
        }
    }

    private String buildEmailBody(String otp, Duration expire) {
        long minutes = expire.toMinutes();
        return """
            <div style="font-family: 'Apple SD Gothic Neo', 'Malgun Gothic', sans-serif; max-width: 600px;">
              <h2>이메일 인증번호 안내</h2>
              <p>아래 인증번호를 입력하여 이메일 인증을 완료해주세요.</p>
              <div style="font-size: 28px; font-weight: bold; letter-spacing: 4px; margin: 16px 0;">
                %s
              </div>
              <p>인증번호는 %d분 동안만 유효합니다.</p>
            </div>
            """.formatted(otp, minutes);
    }
}
