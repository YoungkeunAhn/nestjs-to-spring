package com.example.study;

import com.example.study.order.Order;
import com.example.study.order.OrderItem;
import com.example.study.order.OrderRepository;
import com.example.study.order.dto.OrderResponse;
import com.example.study.product.Product;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import java.util.function.Supplier;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.support.TransactionTemplate;

/** 주문 3건, 주문마다 항목 2개, 상품은 모두 다르게 넣고 쿼리 수를 센다. */
abstract class OrderListTest extends PostgresTest {

    @Autowired OrderRepository orderRepository;
    @Autowired EntityManager em;
    @Autowired TransactionTemplate tx;
    private Statistics statistics;

    @BeforeEach
    void setUp() {
        tx.executeWithoutResult(status -> {
            em.createQuery("delete from OrderItem").executeUpdate();
            em.createQuery("delete from Order").executeUpdate();
            em.createQuery("delete from Product").executeUpdate();
            for (int i = 1; i <= 3; i++) {
                Order order = new Order("customer" + i, "seoul");
                for (int j = 1; j <= 2; j++) {
                    Product product = new Product("product" + i + "-" + j, BigDecimal.TEN, 10);
                    em.persist(product);
                    order.addItem(new OrderItem(product, 1));
                }
                em.persist(order);
            }
        });
        statistics = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
    }

    /** 조회부터 응답 DTO로 바꾸는 데까지 나간 쿼리 수 */
    long countQueries(String label, Supplier<List<Order>> find) {
        statistics.clear();
        int size = tx.execute(status -> find.get().stream().map(OrderResponse::from).toList()).size();
        long count = statistics.getPrepareStatementCount();
        System.out.println("[" + label + "] orders=" + size + ", queries=" + count);
        return count;
    }
}
