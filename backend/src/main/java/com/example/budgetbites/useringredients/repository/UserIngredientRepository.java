package com.example.budgetbites.useringredients.repository;

import com.example.budgetbites.useringredients.entity.UserIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserIngredientRepository extends JpaRepository<UserIngredient, Long> {
    List<UserIngredient> findByUserIdOrderByIngredientNameAsc(Long userId);

    Optional<UserIngredient> findByUserIdAndIngredientId(Long userId, Long ingredientId);

    boolean existsByUserIdAndIngredientId(Long userId, Long ingredientId);
}
