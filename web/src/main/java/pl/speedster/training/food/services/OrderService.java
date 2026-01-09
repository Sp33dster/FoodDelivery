package pl.speedster.training.food.services;

import pl.speedster.training.food.converter.CartConverter;
import pl.speedster.training.food.converter.OrderConverter;
import pl.speedster.training.food.domain.Cart;
import pl.speedster.training.food.domain.Customer;
import pl.speedster.training.food.domain.Order;
import pl.speedster.training.food.model.CartModel;
import pl.speedster.training.food.model.OrderModel;
import pl.speedster.training.food.service.FoodDeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.FORBIDDEN;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final FoodDeliveryService foodDeliveryService;
    private final CartConverter cartConverter;
    private final OrderConverter orderConverter;

    public ResponseEntity<OrderModel> createOrder(CartModel cartModel)  {
        String username = currentUser();
        Customer customer = foodDeliveryService
                .findCustomerUserByUserName(username)
                .orElseThrow(() -> new NoSuchElementException("Customer not found: " + username));

        Cart cart = cartConverter.convertCartModeltoCart(cartModel);
        customer.setCart(cart);

        Order created = foodDeliveryService.createOrder(customer);
        return ResponseEntity.status(201).body(orderConverter.convertOrderToOrderModel(created));
    }

    public ResponseEntity<OrderModel> getOrderById(Long orderId)  {
        String username = currentUser();

        Order order = foodDeliveryService
                .findOrderById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Order not found: " + orderId));

        String owner = order.getCustomer().getUserName();
        if (!username.equals(owner)) {
            throw new ResponseStatusException(FORBIDDEN,
                    "Order " + orderId + " is not owned by " + username);
        }
        return ResponseEntity.ok(orderConverter.convertOrderToOrderModel(order));
    }


    public ResponseEntity<List<OrderModel>> getAllUserOrders()  {
        String username = currentUser();

        List<Order> orders = foodDeliveryService.findByCustomerUserName(username)
                .orElse(List.of());

        List<OrderModel> models = orders.stream()
                .map(orderConverter::convertOrderToOrderModel)
                .collect(Collectors.toList());

        return ResponseEntity.ok(models);
    }

    private String currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            throw new ResponseStatusException(FORBIDDEN, "Unauthenticated");
        }
        return auth.getName();
    }
}
