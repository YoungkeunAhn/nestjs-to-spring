package com.example.study;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.study.user.User;
import com.example.study.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/** 클래스에 readOnly = true를 두고 쓰기 메서드의 @Transactional을 빼먹으면? */
@Import(Q3ReadOnlyTransactionTest.SignupService.class)
class Q3ReadOnlyTransactionTest extends PostgresTest {

    @TestConfiguration
    @Transactional(readOnly = true)
    static class SignupService {
        @Autowired UserRepository userRepository;

        public User forgot(String email) {
            return userRepository.save(new User(email, "hash", "tester"));
        }

        @Transactional
        public User annotated(String email) {
            return userRepository.save(new User(email, "hash", "tester"));
        }
    }

    @Autowired SignupService service;
    @Autowired UserRepository userRepository;

    @Test
    void 빼먹으면_예외_없이_저장만_안_된다() {
        User returned = service.forgot("forgot@test.com");

        System.out.println("[Q3] returned uuid=" + returned.getUuid()
                + ", exists=" + userRepository.existsByEmail("forgot@test.com"));
        assertThat(returned.getUuid()).isNotNull();
        assertThat(userRepository.existsByEmail("forgot@test.com")).isFalse();
    }

    @Test
    void 메서드에_다시_붙이면_저장된다() {
        service.annotated("annotated@test.com");
        assertThat(userRepository.existsByEmail("annotated@test.com")).isTrue();
    }
}
