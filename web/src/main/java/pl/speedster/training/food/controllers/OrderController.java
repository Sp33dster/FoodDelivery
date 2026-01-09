package pl.speedster.training.food.controllers;

import pl.speedster.training.food.api.OrderServiceApi;
import pl.speedster.training.food.model.CartModel;
import pl.speedster.training.food.model.OrderModel;
import pl.speedster.training.food.services.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class OrderController implements OrderServiceApi {


    private final OrderService orderService;


    @Override
    public ResponseEntity<OrderModel> createOrder(CartModel cartModel) {
        return orderService.createOrder(cartModel);
    }

    @Override
    public ResponseEntity<OrderModel> getOrder(Long orderId)  {
        return orderService.getOrderById(orderId);
    }

    @Override
    public ResponseEntity<List<OrderModel>> getOrders()  {
        return orderService.getAllUserOrders();
    }


}
