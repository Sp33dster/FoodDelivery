package pl.speedster.training.food.domain;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customer")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"orders"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Customer extends Credentials {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal balance;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();

    @Transient
    private Cart cart = new Cart();

    public Customer(String userName, String password, long id, String name, BigDecimal balance, Cart cart) {
        super(userName, password);
        this.id = id;
        this.name = name;
        this.balance = balance;
        this.cart = cart;
    }

    public static class Builder {
        private String userName;
        private String password;
        private long id;
        private String name;
        private BigDecimal balance;
        private List<Order> orders = new ArrayList<>();
        private Cart cart;

        public Builder userName(String userName) {
            this.userName = userName;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder orders(List<Order> orders) {
            this.orders = orders;
            return this;
        }

        public Builder id(long id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder balance(BigDecimal balance) {
            this.balance = balance;
            return this;
        }

        public Builder cart(Cart cart) {
            this.cart = cart;
            return this;
        }

        public Customer build() {
            return new Customer(userName, password, id, name, balance, cart);
        }
    }
}
