package com.example.study.order;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("select o from Order o join fetch o.items i join fetch i.product")
    List<Order> findAllWithItems();

    @Query("select o from Order o join fetch o.items i join fetch i.product order by o.id")
    List<Order> findPageWithItems(Pageable pageable);
}
