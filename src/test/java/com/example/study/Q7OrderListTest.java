package com.example.study;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.study.order.Order;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;

/** 주문 목록 하나를 조회하면 쿼리가 몇 번 나가나? */
@ExtendWith(OutputCaptureExtension.class)
@TestPropertySource(properties = "logging.level.org.hibernate.SQL=debug")
class Q7OrderListTest extends OrderListTest {

    @Test
    void findAll은_주문마다_항목을_항목마다_상품을_따로_조회한다() {
        assertThat(countQueries("Q7 findAll", orderRepository::findAll)).isEqualTo(1 + 3 + 6);
    }

    @Test
    void join_fetch는_한_번에_가져온다() {
        assertThat(countQueries("Q7 join fetch", orderRepository::findAllWithItems)).isEqualTo(1);
    }

    @Test
    void Hibernate_7_4는_컬렉션_join_fetch에_페이징을_걸어도_DB에서_자른다(CapturedOutput output) {
        assertThat(countQueries("Q7 join fetch + paging", () -> orderRepository.findPageWithItems(PageRequest.of(0, 2)))).isEqualTo(1);
        assertThat(output).contains("fetch first").doesNotContain("HHH90003004"); // 7.3까지는 이 경고와 함께 메모리에서 잘랐다
    }

    @Test
    void 트랜잭션_밖에서_LAZY를_읽으면_예외가_난다() {
        Order order = orderRepository.findAll().getFirst();

        assertThatThrownBy(() -> order.getItems().size())
                .isInstanceOf(LazyInitializationException.class)
                .satisfies(e -> System.out.println("[Q7] " + e.getMessage()));
    }
}
