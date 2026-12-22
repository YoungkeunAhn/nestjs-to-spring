package com.example.study;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/** 테이블 이름을 왜 user가 아니라 users로 지었나? */
class Q1ReservedWordTest extends PostgresTest {

    @Autowired JdbcTemplate jdbc;

    @Test
    void user는_PostgreSQL_예약어라_테이블을_만들_수_없다() {
        assertThatThrownBy(() -> jdbc.execute("create table user (id bigint)"))
                .rootCause()
                .satisfies(e -> System.out.println("[Q1] " + e.getMessage()))
                .hasMessageContaining("\"user\"");
    }

    @Test
    void users는_앱이_뜰_때_만들어져_있다() {
        assertThatCode(() -> jdbc.execute("select * from users")).doesNotThrowAnyException();
    }
}
