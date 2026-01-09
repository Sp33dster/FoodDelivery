package pl.speedster.training.food.converter;

import pl.speedster.training.food.domain.OrderItem;
import pl.speedster.training.food.model.OrderItemModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderItemConverter {

    private final FoodConverter foodConverter;

    public OrderItemModel convertOrderItemToOrderItemModel(OrderItem item){
        if (item == null) return null;

        OrderItemModel orderItemModel = new OrderItemModel();
        orderItemModel.setId(item.getId());
        orderItemModel.setPieces(item.getPieces());
        orderItemModel.setPrice(item.getPrice());
        orderItemModel.foodModel(foodConverter.convertFoodToFoodModel(item.getFood()));

        return orderItemModel;
    }
}
