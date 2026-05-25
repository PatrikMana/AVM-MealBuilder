package com.example.budgetbites.useringredients.controller;

import com.example.budgetbites.cocktail.dto.response.CocktailResponse;
import com.example.budgetbites.cocktail.dto.response.IngredientResponse;
import com.example.budgetbites.useringredients.dto.request.UserIngredientRequest;
import com.example.budgetbites.useringredients.dto.response.UserIngredientResponse;
import com.example.budgetbites.useringredients.service.UserIngredientService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping({"/user-ingredients"})
@Validated
public class UserIngredientController {

    private static final Logger logger = LoggerFactory.getLogger(UserIngredientController.class);

    private final UserIngredientService userIngredientService;

    public UserIngredientController(UserIngredientService userIngredientService) {
        this.userIngredientService = userIngredientService;
    }

    @PostMapping
    public ResponseEntity<UserIngredientResponse> addIngredient(@Valid @RequestBody UserIngredientRequest request) {
        logger.info("POST /user-ingredients called with payload: userId={}, ingredientId={}, ingredientName={}",
                request.getUserId(), request.getIngredientId(), request.getIngredientName());
        try {
            return ResponseEntity.ok(userIngredientService.addIngredient(
                    request.getUserId(),
                    request.getIngredientId(),
                    request.getIngredientName()
            ));
        } catch (ResponseStatusException rse) {
            logger.warn("Handled error while saving user ingredient for userId={}: {}", request.getUserId(), rse.getReason(), rse);
            throw rse;
        } catch (Exception ex) {
            logger.error("Unexpected error while handling POST /user-ingredients for userId={}: {}", request.getUserId(), ex.getMessage(), ex);
            throw ex;
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<UserIngredientResponse>> getIngredients(@PathVariable Long userId) {
        logger.info("GET /user-ingredients/{} called", userId);
        return ResponseEntity.ok(userIngredientService.getIngredientsForUser(userId));
    }

    @GetMapping("/item/{id}")
    public ResponseEntity<UserIngredientResponse> getIngredient(@PathVariable Long id) {
        logger.info("GET /user-ingredients/item/{} called", id);
        return ResponseEntity.ok(userIngredientService.getIngredient(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserIngredientResponse> updateIngredient(@PathVariable Long id,
                                                                   @Valid @RequestBody UserIngredientRequest request) {
        logger.info("PUT /user-ingredients/{} called with payload: userId={}, ingredientId={}, ingredientName={}",
                id, request.getUserId(), request.getIngredientId(), request.getIngredientName());
        return ResponseEntity.ok(userIngredientService.updateIngredient(
                id,
                request.getUserId(),
                request.getIngredientId(),
                request.getIngredientName()
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIngredient(@PathVariable Long id) {
        logger.info("DELETE /user-ingredients/{} called", id);
        userIngredientService.deleteIngredient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<IngredientResponse>> searchIngredients(@RequestParam String query) {
        logger.info("GET /user-ingredients/search called with query={}", query);
        return ResponseEntity.ok(userIngredientService.searchAvailableIngredients(query));
    }

    @GetMapping("/{userId}/cocktails")
    public ResponseEntity<List<CocktailResponse>> getCocktailsFromUserIngredients(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "false") boolean matchAll) {
        logger.info("GET /user-ingredients/{}/cocktails called with matchAll={}", userId, matchAll);
        return ResponseEntity.ok(userIngredientService.getCocktailsFromUserIngredients(userId, matchAll));
    }
}
