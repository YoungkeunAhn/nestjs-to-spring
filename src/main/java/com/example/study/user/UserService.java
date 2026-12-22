package com.example.study.user;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.study.global.exception.BusinessException;
import com.example.study.user.dto.LoginRequest;
import com.example.study.user.dto.SignUpRequest;
import com.example.study.user.dto.UserResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse signup(SignUpRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw BusinessException.conflict("ALREADY_EXIST_EMAIL", "존재하는 이메일 입니다.");
        }

        String encodePassword = passwordEncoder.encode(request.password());
        User user = new User(request.email(), encodePassword, request.name());
        User saved = userRepository.save(user);

        return UserResponse.from(saved);
    }

    public UserResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS",
                        "이메일 또는 비밀번호가 올바르지 않습니다."));

        String hashPassword = user.getPassword();
        if (!passwordEncoder.matches(request.password(), hashPassword)) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "이메일 또는 비밀번호가 올바르지 않습니다.");
        }

        return UserResponse.from(user);
    }
}
