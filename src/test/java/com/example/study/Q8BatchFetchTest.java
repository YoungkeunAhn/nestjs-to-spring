package com.example.study;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;

/** 페이징을 하면서 N+1을 줄이려면? */
@TestPropertySource(properties = {
        "spring.jpa.properties.hibernate.default_batch_fetch_size=100",
        "logging.level.org.hibernate.SQL=debug"
})
class Q8BatchFetchTest extends OrderListTest {

    @Test
    void batch_size를_정하면_테이블마다_한_번씩_조회한다() {
        assertThat(countQueries("Q8 batch", orderRepository::findAll)).isEqualTo(1 + 1 + 1);
    }

    @Test
    void 페이징을_걸어도_쿼리_수가_늘지_않는다() {
        // 주문 3건 중 2건만 읽는다. 전체 건수를 세는 count 쿼리 1번이 더해진다
        assertThat(countQueries("Q8 batch + paging",
                () -> orderRepository.findAll(PageRequest.of(0, 2)).getContent())).isEqualTo(1 + 1 + 1 + 1);
    }
}
