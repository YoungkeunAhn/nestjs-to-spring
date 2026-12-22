package com.example.study;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.study.user.User;
import com.example.study.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;

/** UserRepository에는 구현이 없는데 왜 동작하나? */
class Q2EmptyRepositoryTest extends PostgresTest {

    interface TypoRepository extends JpaRepository<User, UUID> {
        Optional<User> findByEmial(String email); // email 오타
    }

    @Autowired UserRepository userRepository;
    @Autowired EntityManager em;

    @Test
    void 주입된_객체는_Spring이_실행_중에_만든_프록시다() {
        System.out.println("[Q2] " + userRepository.getClass().getName());
        assertThat(Proxy.isProxyClass(userRepository.getClass())).isTrue();
    }

    @Test
    void 메서드_이름에_오타가_있으면_호출하기_전_만드는_단계에서_실패한다() {
        assertThatThrownBy(() -> new JpaRepositoryFactory(em).getRepository(TypoRepository.class))
                .satisfies(e -> {
                    for (Throwable t = e; t != null; t = t.getCause()) System.out.println("[Q2] " + t.getMessage());
                })
                .hasStackTraceContaining("emial");
    }
}
