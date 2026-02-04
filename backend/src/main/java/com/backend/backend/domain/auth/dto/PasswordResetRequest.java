package com.backend.backend.domain.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetRequest {
    @Pattern(
            regexp = "^[a-zA-Z0-9.%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
            message = "올바른 이메일 형식이 아닙니다"
    )
    @NotBlank(message = "이메일은 필수입니다")
    private String email;

    @Size(min = 8, max = 64, message = "비밀번호는 8~64자여야 합니다")
    @Pattern(
            regexp = "^(?=.{8,64}$)(?=.*[A-Z])[A-Za-z0-9!@#$]+$\n",
            message = "비밀번호는 영문/숫자와 !@#$만 사용할 수 있으며, 대문자가 1개 이상 포함되어야 합니다"
    )
    @NotBlank(message = "새 비밀번호는 필수입니다")
    private String newPassword;

    @NotBlank(message = "인증 토큰은 필수입니다")
    private String verificationToken;

}
