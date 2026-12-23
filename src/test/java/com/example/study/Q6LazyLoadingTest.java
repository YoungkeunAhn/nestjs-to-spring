package com.example.study;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

/** LAZY와 EAGER는 쿼리가 언제, 몇 번 나가나? 상품이 서로 다른 주문 항목 3건으로 센다. */
@Transactional
class Q6LazyLoadingTest extends PostgresTest {

    @Entity(name = "SampleProduct")
    static class Product {
        @Id @GeneratedValue Long id;
        String name = "keyboard";
    }

    @Entity(name = "LazyItem")
    static class LazyItem {
        @Id @GeneratedValue Long id;
        @ManyToOne(fetch = FetchType.LAZY) Product product;
    }

    @Entity(name = "DefaultItem")
    static class DefaultItem {
        @Id @GeneratedValue Long id;
        @ManyToOne Product product; // fetch를 적지 않음
    }

    @Autowired EntityManager em;
    Statistics statistics;

    @BeforeEach
    void setUp() {
        for (int i = 0; i < 3; i++) {
            LazyItem lazy = new LazyItem();
            DefaultItem byDefault = new DefaultItem();
            em.persist(lazy.product = new Product());
            em.persist(byDefault.product = new Product());
            em.persist(lazy);
            em.persist(byDefault);
        }
        em.flush();
        em.clear();
        statistics = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
    }

    @Test
    void LAZY는_연관_엔티티를_읽는_순간_쿼리가_나간다() {
        List<LazyItem> items = em.createQuery("select i from LazyItem i", LazyItem.class).getResultList();
        long before = statistics.getPrepareStatementCount();
        items.forEach(i -> org.hibernate.Hibernate.initialize(i.product));
        long after = statistics.getPrepareStatementCount();

        System.out.println("[Q6] LAZY before=" + before + ", after=" + after);
        assertThat(before).isEqualTo(1);
        assertThat(after).isEqualTo(1 + 3);
    }

    @Test
    void ManyToOne의_기본값은_EAGER라_읽지_않아도_쿼리가_나간다() {
        em.createQuery("select i from DefaultItem i", DefaultItem.class).getResultList();

        System.out.println("[Q6] default=" + statistics.getPrepareStatementCount());
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1 + 3);
    }

    @Test
    void join_fetch로_한_번에_가져온다() {
        List<LazyItem> items = em.createQuery("select i from LazyItem i join fetch i.product", LazyItem.class).getResultList();
        items.forEach(i -> org.hibernate.Hibernate.initialize(i.product));

        System.out.println("[Q6] join fetch=" + statistics.getPrepareStatementCount());
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }
}
