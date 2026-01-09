package pl.speedster.training.food.converter;

import pl.speedster.training.food.domain.Order;
import pl.speedster.training.food.model.OrderItemModel;
import pl.speedster.training.food.model.OrderModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderConverter {

    private final OrderItemConverter orderItemConverter;

    public OrderModel convertOrderToOrderModel(Order order){
        if (order == null) return null;

        OrderModel orderModel = new OrderModel();
        orderModel.setId(order.getOrderId());
        orderModel.setPrice(order.getPrice());
        orderModel.setTimestampCreated(order.getTimestampCreated().toString());

        List<OrderItemModel> items = order.getOrderItems()
                .stream()
                .map(orderItemConverter::convertOrderItemToOrderItemModel)
                .toList();
        orderModel.setOrderItemModels(items);

        return orderModel;
    }
}
