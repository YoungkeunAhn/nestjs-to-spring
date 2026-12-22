package com.example.study.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignUpRequest(
        @NotBlank(message = "이메일은 필수 입니다.") @Email String email,
        @NotBlank(message = "이름은 필수 입니다.") @Size(min = 2, max = 100, message = "이름은 2~100자 입니다") String name,
        @NotBlank(message = "비밀번호는 필수입니다.") @Size(min = 6, max = 100, message = "비밀번호는 6~100자 입니다") String password) {
}