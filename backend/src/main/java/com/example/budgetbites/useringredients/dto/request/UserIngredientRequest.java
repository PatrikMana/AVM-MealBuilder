package com.example.budgetbites.useringredients.dto.request;

import jakarta.validation.constraints.NotNull;

public class UserIngredientRequest {

    @NotNull
    private Long userId;

    private Long ingredientId;
    private String ingredientName;

    public UserIngredientRequest() {}

    public UserIngredientRequest(Long userId, Long ingredientId, String ingredientName) {
        this.userId = userId;
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(Long ingredientId) {
        this.ingredientId = ingredientId;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public void setIngredientName(String ingredientName) {
        this.ingredientName = ingredientName;
    }
}
