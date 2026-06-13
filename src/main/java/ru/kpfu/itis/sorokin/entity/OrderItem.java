package ru.kpfu.itis.sorokin.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @Override
    public final int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) {return true;}

        if (o == null) {return false;}

        if (Hibernate.getClass(this) != Hibernate.getClass(o)) {
            return false;
        }

        OrderItem other = (OrderItem) o;

        return id != null && id.equals(other.id);
    }

    public static OrderItem createNew(String productName, Integer quantity, BigDecimal price) {
        OrderItem orderItem = new OrderItem();
        orderItem.setProductName(productName);
        orderItem.setQuantity(quantity);
        orderItem.setPrice(price);
        return orderItem;
    }
}
