package pl.speedster.training.food.data;

import pl.speedster.training.food.domain.Customer;
import pl.speedster.training.food.domain.Food;
import pl.speedster.training.food.domain.Order;

import java.util.List;

public interface DataStore {

    void init();

    List<Customer> getCustomers();

    List<Food> getFoods();

    List<Order> getOrders();

    Order createOrder(Order order);

    void writeOrders();
}
