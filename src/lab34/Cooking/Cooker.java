package lab34.Cooking;

import lab34.TimeDependent;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 * Абстрактная кухня или печь, на которой готовится еда
 */
public class Cooker {
    private final float rate;
    private final float efficiency;
    private final float burnChance; // вероятность, что блюдо подгорит
    private final Random random;
    private final Map<Cookable, Float> contents;

    public Cooker(float rate, float efficiency) {
        this(rate, efficiency, 0f, new Random());
    }

    public Cooker(float rate, float efficiency, float burnChance, Random random) {
        if (!(burnChance >= 0 && burnChance <= 1)) {
            throw new IllegalArgumentException("Вероятность должна быть от 0 до 1: " + burnChance);
        }
        this.rate = rate;
        this.efficiency = efficiency;
        this.burnChance = burnChance;
        this.random = Objects.requireNonNull(random, "random");
        this.contents = new HashMap<>();
    }

    /**
     * @throws BurnedFoodException (unchecked) если блюдо случайно подгорело
     */
    public Food cook(TimeDependent actor, Recipe recipe) {
        actor.advanceTime(recipe.time() * rate);

        for (Map.Entry<Cookable, Float> entry : recipe.ingredients().entrySet()) {
            if (!contents.containsKey(entry.getKey()) || entry.getValue() > contents.get(entry.getKey())) {
                return new Food(0, "slop");
            }
        }

        contents.clear();
        if (random.nextFloat() < burnChance) {
            throw new BurnedFoodException(recipe.result().name());
        }
        return new Food(recipe.result().satiety() * efficiency, recipe.result().name());
    }

    public void put(Cookable cookable, float amount) {
        contents.put(cookable, amount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cooker cooker = (Cooker) o;
        return Float.compare(rate, cooker.rate) == 0
                && Float.compare(efficiency, cooker.efficiency) == 0
                && Float.compare(burnChance, cooker.burnChance) == 0
                && contents.equals(cooker.contents);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rate, efficiency, burnChance, contents);
    }

    @Override
    public String toString() {
        return String.format("Cooker{rate=%.2f, efficiency=%.2f, burnChance=%.2f, contents=%s}",
                rate, efficiency, burnChance, contents);
    }
}
