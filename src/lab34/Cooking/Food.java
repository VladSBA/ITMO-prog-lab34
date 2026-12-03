package lab34.Cooking;

import java.util.Objects;

/**
 * Еда, которую может съесть персонаж.
 * @param satiety
 * @param name
 */
public record Food(float satiety, String name) {
    public Food {
        if (!(satiety >= 0)) {
            throw new IllegalArgumentException("Сытность не может быть отрицательной: " + satiety);
        }
        Objects.requireNonNull(name, "name");
    }

    // equals() и hashCode() для record генерируются компилятором по всем компонентам
    @Override
    public String toString() {
        return String.format("%s (сытность %.2f)", name, satiety);
    }
}
