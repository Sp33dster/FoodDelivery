package pl.speedster.training.food.manager;

import pl.speedster.training.food.domain.Cart;
import pl.speedster.training.food.domain.Customer;
import pl.speedster.training.food.domain.Order;
import pl.speedster.training.food.domain.OrderItem;
import pl.speedster.training.food.repository.OrderRepository;
import pl.speedster.training.food.service.LowBalanceException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@Service
public class OrderManager {

    private final OrderRepository orderRepository;

    @Transactional
    public Order createOrder(Customer customer) {
        Cart cart = customer.getCart();
        if (cart == null) {
            throw new IllegalStateException("Cart is not initialized.");
        }
        if (cart.getOrderItems() == null || cart.getOrderItems().isEmpty()) {
            throw new IllegalStateException("Cart is empty.");
        }

        if (customer.getBalance().compareTo(cart.getPrice()) < 0) {
            throw new LowBalanceException(
                    "Customer's balance: " + customer.getBalance() + ", total price of cart: " + cart.getPrice()
            );
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setTimestampCreated(LocalDateTime.now());
        order.setPrice(cart.getPrice());

        for (OrderItem ci : cart.getOrderItems()) {
            OrderItem oi = new OrderItem(ci.getFood(), ci.getPieces(), ci.getPrice());
            order.addItem(oi);
        }
        Order saved = orderRepository.save(order);

        customer.setBalance(customer.getBalance().subtract(saved.getPrice()));
        cart.getOrderItems().clear();
        cart.setPrice(new BigDecimal("0.00"));

        return saved;
    }
}
