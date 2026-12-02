package lab34.Cooking;

import lab34.Person;

import java.util.HashMap;
import java.util.Map;

public class Cooker {
    private final float rate;
    private final float efficiency;
    private final Map<Cookable, Float> contents;

    public Cooker(float rate, float efficiency) {
        this.rate = rate;
        this.efficiency = efficiency;
        this.contents = new HashMap<>();
    }

    public Food cook(Person person, Recipe recipe) {
        person.advanceTime(recipe.time() * rate);

        for (Map.Entry<Cookable, Float> entry : recipe.ingredients().entrySet()) {
            if (!contents.containsKey(entry.getKey()) || entry.getValue() > contents.get(entry.getKey())) {
                return new Food(0, "slop");
            }
        }

        contents.clear();
        return new Food(recipe.result().satiety() * efficiency, recipe.result().name());
    }

    public void put(Cookable cookable, float amount) {
        contents.put(cookable, amount);
    }

}
