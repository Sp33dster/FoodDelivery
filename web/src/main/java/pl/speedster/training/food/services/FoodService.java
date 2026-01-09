package pl.speedster.training.food.services;

import pl.speedster.training.food.converter.FoodConverter;
import pl.speedster.training.food.domain.Food;
import pl.speedster.training.food.model.FoodModel;
import pl.speedster.training.food.service.FoodDeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FoodService {

    private final FoodDeliveryService foodDeliveryService;
    private final FoodConverter foodConverter;

    public ResponseEntity<List<FoodModel>> getAllFoods() {
        List<Food> listOfFoods = foodDeliveryService.listAllFood();
        List<FoodModel> foodModelsList = foodConverter.convertListOfFoodsToListOfFoodModels(listOfFoods);

        return ResponseEntity.ok(foodModelsList);
    }
}
