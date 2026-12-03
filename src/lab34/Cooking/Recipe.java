package lab34.Cooking;

import java.util.Map;
import java.util.Objects;

/**
 * Рецепт, по которому можно готовить еду на Cooker.
 * @param ingredients
 * @param time
 * @param result
 */
public record Recipe(Map<Cookable, Float> ingredients, float time, Food result) {
    public Recipe {
        if (ingredients == null || ingredients.isEmpty()) {
            throw new IllegalArgumentException("У рецепта должен быть хотя бы один ингредиент");
        }
        if (!(time >= 0)) {
            throw new IllegalArgumentException("Время приготовления не может быть отрицательным: " + time);
        }
        Objects.requireNonNull(result, "result");
        ingredients = Map.copyOf(ingredients);
    }
}
