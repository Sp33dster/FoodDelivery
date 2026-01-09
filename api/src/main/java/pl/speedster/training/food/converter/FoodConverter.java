package pl.speedster.training.food.converter;

import pl.speedster.training.food.domain.Food;
import pl.speedster.training.food.model.FoodModel;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class FoodConverter {

    public FoodModel convertFoodToFoodModel(Food food){
        if (food == null) return null;

        FoodModel foodModel = new FoodModel(food.getId(), food.getName());
        foodModel.setCalorie(food.getCalorie());
        foodModel.setDescription(food.getDescription());
        foodModel.setPrice(food.getPrice());

        return foodModel;
    }

    public List<FoodModel> convertListOfFoodsToListOfFoodModels(List<Food> foods){
        if (foods == null) return List.of();

        return foods.stream()
                .filter(Objects::nonNull)
                .map(this::convertFoodToFoodModel)
                .collect(Collectors.toList());
    }
}
