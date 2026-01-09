package pl.speedster.training.food.controllers;

import pl.speedster.training.food.api.FoodServiceApi;
import pl.speedster.training.food.model.FoodModel;
import pl.speedster.training.food.services.FoodService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class FoodController implements FoodServiceApi {

    private final FoodService foodService;
    @Override
    public ResponseEntity<List<FoodModel>> getFoods(){
        return foodService.getAllFoods();
    }

}
