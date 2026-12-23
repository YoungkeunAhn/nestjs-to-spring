package com.example.study.order;

import com.example.study.global.entity.BaseTimeEntity;
import com.example.study.global.exception.BusinessException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "orders")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String customerName;

    @Column(nullable = false, length = 255)
    private String shippingAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    public Order(String customerName, String shippingAddress) {
        this.customerName = customerName;
        this.shippingAddress = shippingAddress;
        this.status = OrderStatus.PENDING_PAYMENT;
        this.totalAmount = BigDecimal.ZERO;
    }

    public void addItem(OrderItem item) {
        this.items.add(item);
        item.assignOrder(this);
        this.totalAmount = this.totalAmount.add(item.getLineAmount());
    }

    public void markPaid() {
        if (this.status != OrderStatus.PENDING_PAYMENT) {
            throw BusinessException.conflict("INVALID_ORDER_STATE", "결제 대기 상태의 주문만 결제할 수 있습니다.");
        }
        this.status = OrderStatus.PAID;
    }

    public void markShipped() {
        if (this.status != OrderStatus.PAID) {
            throw BusinessException.conflict("INVALID_ORDER_STATE", "결제 완료 상태의 주문만 배송 시작할 수 있습니다.");
        }
        this.status = OrderStatus.SHIPPED;
    }

    public void markDelivered() {
        if (this.status != OrderStatus.SHIPPED) {
            throw BusinessException.conflict("INVALID_ORDER_STATE", "배송 중인 주문만 배송 완료 처리할 수 있습니다.");
        }
        this.status = OrderStatus.DELIVERED;
    }

    public void cancel() {
        if (this.status == OrderStatus.SHIPPED || this.status == OrderStatus.DELIVERED) {
            throw BusinessException.conflict("CANNOT_CANCEL", "이미 배송이 시작된 주문은 취소할 수 없습니다.");
        }
        if (this.status == OrderStatus.CANCELLED) {
            throw BusinessException.conflict("ALREADY_CANCELLED", "이미 취소된 주문입니다.");
        }
        this.status = OrderStatus.CANCELLED;
    }
}
