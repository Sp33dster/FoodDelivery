package pl.speedster.training.food.service;

import pl.speedster.training.food.domain.Credentials;
import pl.speedster.training.food.domain.Customer;
import pl.speedster.training.food.domain.Food;
import pl.speedster.training.food.domain.Order;

import java.util.List;
import java.util.Optional;

public interface FoodDeliveryService {
    Customer authenticate(Credentials credentials) throws AuthenticationException;

    List<Food> listAllFood();

    void updateCart(Customer customer, Food food, int pieces) throws LowBalanceException;

    Order createOrder(Customer customer) throws IllegalStateException;

    Optional<Customer> findCustomerUserByUserName(String username);

    Optional<Order> findOrderById(Long orderId);

    Optional<List<Order>> findByCustomerUserName(String username);
}
