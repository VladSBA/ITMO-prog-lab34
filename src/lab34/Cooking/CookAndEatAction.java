package lab34.Cooking;

import lab34.Action;
import lab34.Person;
import lab34.cultivation.Plant;
import lab34.cultivation.PlantStorage;

import java.util.Objects;

public class CookAndEatAction extends Action {
    private final Cooker cooker;
    private final Recipe recipe;
    private final PlantStorage ingredientStorage;

    public CookAndEatAction(Cooker cooker, Recipe recipe, PlantStorage grainStorage) {
        super(recipe.time(), 0.02f, "Приготовить и съесть: " + recipe.result().name());
        this.cooker = cooker;
        this.recipe = recipe;
        this.ingredientStorage = grainStorage;
    }

    @Override
    public void perform(Person performer) {
        fillCooker();
        performer.consumeSatiety(getConsumption());

        try {
            Food meal = cooker.cook(performer, recipe);
            if (!performer.isAlive()) {
                System.out.printf("День %.1f. Умер, пока готовил: %s%n", performer.getLifetime(), meal.name());
                return;
            }
            performer.eat(meal);
            System.out.printf("День %.1f. Приготовил и съел %s, состояние: %s%n", performer.getLifetime(), meal.name(), performer.getState());
        } catch (BurnedFoodException e) {
            System.out.printf("День %.1f. %s%n", performer.getLifetime(), e.getMessage());
        }
    }

    private void fillCooker() {
        for (var entry : recipe.ingredients().entrySet()) {
            if (!(entry.getKey() instanceof Plant plant) || !ingredientStorage.get(plant, entry.getValue())) {
                throw new IllegalStateException("Не удалось достать %s из амбара".formatted(entry.getKey()));
            }
            cooker.put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        CookAndEatAction that = (CookAndEatAction) o;
        return cooker.equals(that.cooker) && recipe.equals(that.recipe) && ingredientStorage.equals(that.ingredientStorage);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), cooker, recipe, ingredientStorage);
    }

    @Override
    public String toString() {
        return "CookAndEatAction{" + super.toString() + ", recipe=" + recipe + "}";
    }
}
