package pl.speedster.training.food.domain;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "_order")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"customer", "orderItems"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @Column(name="id")
    private Long orderId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private LocalDateTime timestampCreated;

    public void addItem(OrderItem item) {
        item.setOrder(this);
        orderItems.add(item);
    }

    public Order(Customer customer) {
        this.customer = customer;
        this.orderItems = customer.getCart().getOrderItems();
        this.price = customer.getCart().getPrice();
        this.timestampCreated = LocalDateTime.now();
        this.orderId = null;
    }

    public Order(Long orderId, long customerId, List<OrderItem> orderItems, BigDecimal price, LocalDateTime timestampCreated) {
        this.orderId = orderId;
        this.customer = customer;
        this.orderItems = orderItems;
        this.price = price;
        this.timestampCreated = timestampCreated;
    }


}
