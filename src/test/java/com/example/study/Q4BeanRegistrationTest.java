package com.example.study;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.study.user.UserService;
import com.example.study.user.dto.UserResponse;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Bean은 어떻게 등록되나? 자동 등록과 직접 등록. */
class Q4BeanRegistrationTest extends PostgresTest {

    @Autowired GenericApplicationContext context;

    @Test
    void UserService는_Service_어노테이션으로_자동_등록된다() {
        var definition = context.getBeanDefinition("userService");
        System.out.println("[Q4] userService: class=" + definition.getBeanClassName() + ", factoryMethod=" + definition.getFactoryMethodName());
        assertThat(definition.getFactoryMethodName()).isNull();
        assertThat(context.getBeansOfType(UserService.class)).hasSize(1);
    }

    @Test
    void PasswordEncoder는_Bean_메서드로_직접_등록된다() {
        var definition = context.getBeanDefinition("passwordEncoder");
        System.out.println("[Q4] passwordEncoder: factoryBean=" + definition.getFactoryBeanName() + ", factoryMethod=" + definition.getFactoryMethodName());
        assertThat(definition.getFactoryMethodName()).isEqualTo("passwordEncoder");
        assertThat(context.getBeansOfType(PasswordEncoder.class)).hasSize(1);
    }

    @Test
    void 응답_DTO는_Bean이_아니다() {
        assertThat(Arrays.asList(context.getBeanNamesForType(UserResponse.class))).isEmpty();
    }
}
