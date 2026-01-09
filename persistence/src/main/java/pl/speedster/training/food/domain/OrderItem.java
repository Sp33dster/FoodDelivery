package pl.speedster.training.food.domain;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_item")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"order", "food"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "food_id")
    private Food food;

    @Column(nullable = false)
    private int pieces;

    @Column(nullable = false)
    private BigDecimal price;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    public OrderItem(Food food, int pieces, BigDecimal price) {
        this.food = food;
        this.pieces = pieces;
        this.price = price;
    }

    public static class Builder {
        private Food food;
        private int pieces;
        private BigDecimal price;

        public Builder food(Food food) {
            this.food = food;
            return this;
        }

        public Builder pieces(int pieces) {
            this.pieces = pieces;
            return this;
        }

        public Builder price(BigDecimal price) {
            this.price = price;
            return this;
        }

        public OrderItem build() {
            return new OrderItem(food, pieces, price);
        }
    }
}
