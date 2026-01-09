package pl.speedster.training.food.service;


import pl.speedster.training.food.aspect.EnableArgumentLogging;
import pl.speedster.training.food.aspect.EnableExecutionTimeLogging;
import pl.speedster.training.food.aspect.EnableReturnValueLogging;
import pl.speedster.training.food.domain.*;
import pl.speedster.training.food.domain.Credentials;
import pl.speedster.training.food.domain.Customer;
import pl.speedster.training.food.domain.Food;
import pl.speedster.training.food.domain.Order;
import pl.speedster.training.food.manager.CartManager;
import pl.speedster.training.food.manager.OrderManager;
import pl.speedster.training.food.repository.CustomerRepository;
import pl.speedster.training.food.repository.FoodRepository;
import pl.speedster.training.food.repository.OrderRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Service
public class DefaultFoodDeliveryService implements FoodDeliveryService {

    private final CustomerRepository customerRepository;
    private final FoodRepository foodRepository;
    private final OrderRepository orderRepository;
    private final CartManager cartManager;
    private final OrderManager orderManager;

    @Override
    @EnableArgumentLogging
    @EnableReturnValueLogging
    @EnableExecutionTimeLogging
    @Transactional(readOnly = true)
    public Customer authenticate(Credentials credentials) throws AuthenticationException {
        return customerRepository
                .findByUserNameAndPassword(credentials.getUserName(), credentials.getPassword())
                .orElseThrow(() -> new AuthenticationException("Invalid credentials"));
    }

    @Override
    @EnableReturnValueLogging
    @EnableExecutionTimeLogging
    @Transactional(readOnly = true)
    public List<Food> listAllFood() {
        return foodRepository.findAll();
    }

    @Override
    @EnableArgumentLogging
    @EnableExecutionTimeLogging
    @Transactional
    public void updateCart(Customer customer, Food food, int pieces) throws LowBalanceException {
        cartManager.updateCart(customer, food, pieces);
    }

    @Override
    @EnableReturnValueLogging
    @EnableExecutionTimeLogging
    @Transactional
    public Order createOrder(Customer detachedCustomer) throws IllegalStateException {

        Customer managed = customerRepository.findById(detachedCustomer.getId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + detachedCustomer.getId()));

        managed.setCart(detachedCustomer.getCart());

        return orderManager.createOrder(managed);
    }

    @Override
    @EnableReturnValueLogging
    @EnableExecutionTimeLogging
    @Transactional
    public Optional<Customer> findCustomerUserByUserName(String username) {
        return customerRepository.findByUserName(username);
    }

    @Override
    @EnableReturnValueLogging
    @EnableExecutionTimeLogging
    @Transactional
    public Optional<Order> findOrderById(Long orderId) {
        return orderRepository.findById(orderId);
    }

    @Override
    @EnableReturnValueLogging
    @EnableExecutionTimeLogging
    @Transactional
    public Optional<List<Order>> findByCustomerUserName(String username) {
        return orderRepository.findByCustomerUserName(username);
    }
}
