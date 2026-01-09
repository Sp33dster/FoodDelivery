package pl.speedster.training.food.converter;

import pl.speedster.training.food.domain.Cart;
import pl.speedster.training.food.domain.Food;
import pl.speedster.training.food.domain.OrderItem;
import pl.speedster.training.food.model.CartModel;
import pl.speedster.training.food.model.OrderItemModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CartConverter {


    public Cart convertCartModeltoCart(CartModel model){
        if (model == null) return null;
        Cart cart = new Cart();

        List<OrderItem> items = model.getOrderItemModels().stream().
                map(this::convertOrderItemModelToOrderItem).
                collect(Collectors.toList());

        cart.setOrderItems(items);
        cart.setPrice(model.getPrice());

        return cart;
    }

    private OrderItem convertOrderItemModelToOrderItem(OrderItemModel orderItemModel) {
        OrderItem orderItem = new OrderItem();
        orderItem.setPieces(orderItemModel.getPieces());
        orderItem.setPrice(orderItemModel.getPrice());

        Food food = new Food();
        if (orderItemModel.getFoodModel() != null) {
            food.setId(orderItemModel.getFoodModel().getId());
            food.setName(orderItemModel.getFoodModel().getName());
            food.setCalorie(orderItemModel.getFoodModel().getCalorie());
            food.setDescription(orderItemModel.getFoodModel().getDescription());
            food.setPrice(orderItemModel.getFoodModel().getPrice());
        }
        orderItem.setFood(food);
        return orderItem;
    }
}
