package com.example.budgetbites.useringredients.dto.response;

import com.example.budgetbites.useringredients.entity.UserIngredient;

public class UserIngredientResponse {

    private Long id;
    private Long userId;
    private Long ingredientId;
    private String ingredientName;

    public UserIngredientResponse() {}

    public UserIngredientResponse(Long id, Long userId, Long ingredientId, String ingredientName) {
        this.id = id;
        this.userId = userId;
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
    }

    public static UserIngredientResponse fromEntity(UserIngredient userIngredient) {
        return new UserIngredientResponse(
                userIngredient.getId(),
                userIngredient.getUserId(),
                userIngredient.getIngredientId(),
                userIngredient.getIngredientName()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
