package pl.speedster.training.food.domain;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "food")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Food {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable=false)
    private String name;

    @Column(nullable=false)
    private BigDecimal calorie;

    @Column(nullable=false)
    private String description;

    @Column(nullable=false)
    private BigDecimal price;

    public Food(String name, BigDecimal calorie, String description, BigDecimal price) {
        this.name = name;
        this.calorie = calorie;
        this.description = description;
        this.price = price;
    }

    public static class Builder {
        private String name;
        private BigDecimal calorie;
        private String description;
        private BigDecimal price;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder calorie(BigDecimal calorie) {
            this.calorie = calorie;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder price(BigDecimal price) {
            this.price = price;
            return this;
        }

        public Food build() {
            return new Food(name, calorie, description, price);
        }
    }
}
