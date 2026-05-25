package com.example.budgetbites.useringredients.service;

import com.example.budgetbites.cocktail.dto.response.CocktailResponse;
import com.example.budgetbites.cocktail.dto.response.IngredientResponse;
import com.example.budgetbites.cocktail.entity.Ingredient;
import com.example.budgetbites.cocktail.repository.IngredientRepository;
import com.example.budgetbites.cocktail.service.CocktailService;
import com.example.budgetbites.useringredients.dto.response.UserIngredientResponse;
import com.example.budgetbites.useringredients.entity.UserIngredient;
import com.example.budgetbites.useringredients.repository.UserIngredientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserIngredientService {

    private static final Logger logger = LoggerFactory.getLogger(UserIngredientService.class);

    private final UserIngredientRepository userIngredientRepository;
    private final IngredientRepository ingredientRepository;
    private final CocktailService cocktailService;

    public UserIngredientService(UserIngredientRepository userIngredientRepository,
                                 IngredientRepository ingredientRepository,
                                 CocktailService cocktailService) {
        this.userIngredientRepository = userIngredientRepository;
        this.ingredientRepository = ingredientRepository;
        this.cocktailService = cocktailService;
    }

    public UserIngredientResponse addIngredient(Long userId, Long ingredientId, String ingredientName) {
        validateUserId(userId);
        Ingredient ingredient = resolveIngredient(ingredientId, ingredientName);

        if (userIngredientRepository.existsByUserIdAndIngredientId(userId, ingredient.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Uživatel už tuto ingredienci má uloženou");
        }

        try {
            UserIngredient saved = userIngredientRepository.save(
                    new UserIngredient(userId, ingredient.getId(), ingredient.getName())
            );
            return UserIngredientResponse.fromEntity(saved);
        } catch (DataAccessException dae) {
            logger.error("Database error while saving user ingredient for userId={}: {}", userId, dae.getMessage(), dae);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Database error: " + dae.getMostSpecificCause().getMessage());
        } catch (Exception ex) {
            logger.error("Unexpected error while saving user ingredient for userId={}: {}", userId, ex.getMessage(), ex);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error: " + ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<UserIngredientResponse> getIngredientsForUser(Long userId) {
        validateUserId(userId);

        try {
            return userIngredientRepository.findByUserIdOrderByIngredientNameAsc(userId).stream()
                    .map(UserIngredientResponse::fromEntity)
                    .collect(Collectors.toList());
        } catch (DataAccessException dae) {
            logger.error("Database error while fetching user ingredients for userId={}: {}", userId, dae.getMessage(), dae);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Database error: " + dae.getMostSpecificCause().getMessage());
        } catch (Exception ex) {
            logger.error("Unexpected error while fetching user ingredients for userId={}: {}", userId, ex.getMessage(), ex);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error: " + ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public UserIngredientResponse getIngredient(Long id) {
        validateId(id);
        return userIngredientRepository.findById(id)
                .map(UserIngredientResponse::fromEntity)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredience uživatele nenalezena"));
    }

    public UserIngredientResponse updateIngredient(Long id, Long userId, Long ingredientId, String ingredientName) {
        validateId(id);
        validateUserId(userId);
        Ingredient ingredient = resolveIngredient(ingredientId, ingredientName);

        UserIngredient existing = userIngredientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredience uživatele nenalezena"));

        userIngredientRepository.findByUserIdAndIngredientId(userId, ingredient.getId())
                .filter(found -> !found.getId().equals(id))
                .ifPresent(found -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Uživatel už tuto ingredienci má uloženou");
                });

        existing.setUserId(userId);
        existing.setIngredientId(ingredient.getId());
        existing.setIngredientName(ingredient.getName());

        try {
            return UserIngredientResponse.fromEntity(userIngredientRepository.save(existing));
        } catch (DataAccessException dae) {
            logger.error("Database error while updating user ingredient id={}: {}", id, dae.getMessage(), dae);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Database error: " + dae.getMostSpecificCause().getMessage());
        } catch (Exception ex) {
            logger.error("Unexpected error while updating user ingredient id={}: {}", id, ex.getMessage(), ex);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error: " + ex.getMessage());
        }
    }

    public void deleteIngredient(Long id) {
        validateId(id);

        if (!userIngredientRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredience uživatele nenalezena");
        }

        try {
            userIngredientRepository.deleteById(id);
        } catch (DataAccessException dae) {
            logger.error("Database error while deleting user ingredient id={}: {}", id, dae.getMessage(), dae);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Database error: " + dae.getMostSpecificCause().getMessage());
        } catch (Exception ex) {
            logger.error("Unexpected error while deleting user ingredient id={}: {}", id, ex.getMessage(), ex);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error: " + ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public List<IngredientResponse> searchAvailableIngredients(String query) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        return ingredientRepository.findByNameContainingIgnoreCase(query.trim()).stream()
                .sorted(Comparator.comparing(Ingredient::getName, String.CASE_INSENSITIVE_ORDER))
                .limit(20)
                .map(IngredientResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CocktailResponse> getCocktailsFromUserIngredients(Long userId, boolean matchAll) {
        validateUserId(userId);
        List<Long> ingredientIds = userIngredientRepository.findByUserIdOrderByIngredientNameAsc(userId).stream()
                .map(UserIngredient::getIngredientId)
                .collect(Collectors.toList());

        if (ingredientIds.isEmpty()) {
            return List.of();
        }

        return cocktailService.getCocktailsByMultipleIngredients(ingredientIds, matchAll);
    }

    private Ingredient resolveIngredient(Long ingredientId, String ingredientName) {
        if (ingredientId != null) {
            return ingredientRepository.findById(ingredientId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredience nenalezena"));
        }

        if (ingredientName == null || ingredientName.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ingredientId nebo ingredientName musí být vyplněný");
        }

        return ingredientRepository.findByNameExact(ingredientName.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredience nenalezena"));
    }

    private void validateUserId(Long userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId nesmí být null");
        }
    }

    private void validateId(Long id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id nesmí být null");
        }
    }
}
