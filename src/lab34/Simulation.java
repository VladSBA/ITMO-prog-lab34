package lab34;

import lab34.Cooking.Cooker;
import lab34.Cooking.Food;
import lab34.Cooking.Recipe;
import lab34.cultivation.Field;
import lab34.cultivation.Grain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Simulation {
    private static final float FIELD_VOLUME = 11f;
    private static final float BARN_VOLUME = 41f;

    private static final ArrayList<Recipe> recipes = new ArrayList<>(List.of(
            new Recipe(Map.of(Grain.RICE, 0.10f), 60f / 1440, new Food(0.90f, "Рисовый хлеб")),
            new Recipe(Map.of(Grain.BARLEY, 0.10f), 70f / 1440, new Food(0.87f, "Ячменный хлеб")),
            new Recipe(Map.of(Grain.RICE, 0.05f, Grain.BARLEY, 0.05f), 75f / 1440, new Food(0.84f, "Хлеб «дружба»")),
            new Recipe(Map.of(Grain.RICE, 0.04f), 12f / 1440, new Food(0.34f, "Рисовая лепёшка")),
            new Recipe(Map.of(Grain.BARLEY, 0.04f), 12f / 1440, new Food(0.32f, "Ячменная лепёшка")),
            new Recipe(Map.of(Grain.RICE, 0.02f, Grain.BARLEY, 0.02f), 15f / 1440, new Food(0.29f, "Лепёшка «дружба»")),
            new Recipe(Map.of(Grain.RICE, 0.06f), 20f / 1440, new Food(0.54f, "Рисовая каша")),
            new Recipe(Map.of(Grain.BARLEY, 0.06f), 25f / 1440, new Food(0.51f, "Ячменная каша")),
            new Recipe(Map.of(Grain.RICE, 0.03f, Grain.BARLEY, 0.03f), 35f / 1440, new Food(0.49f, "Каша «дружба»"))
    ));


    private final Person person;
    private final Cooker cooker;
    private final GrainStorage barn;
    private final Field field;

    public Simulation(float yieldFactor) {
        person = new Person(3);
        cooker = new Cooker(1f, 1f);
        barn = new GrainStorage(BARN_VOLUME);
        field = new Field(yieldFactor, FIELD_VOLUME);
    }

    public void simulateCultivation() {
        field.plant(Grain.BARLEY, 6.7f);
        field.plant(Grain.RICE, 4.2f);

        Field.YieldStatus yieldStatus = field.yield(barn);
        if (yieldStatus == Field.YieldStatus.NOT_ENOUGH_SPACE) {
            System.out.println("Для всего зерна не хватило места");
        } else {
            System.out.println("Для всего зерна хватило места");
        }
    }

    public void simulateLife() {
        while (true) {
            if (person.getState() == Person.State.DEAD) {
                System.out.printf("Еды хватило на %.2f дней%n", person.getLifetime());
                return;
            }

            while (person.getState().compareTo(Person.State.NORMAL) >= 0) {
                boolean ate = false;
                for (Recipe recipe : recipes) {
                    boolean enough = true;
                    for (var entry : recipe.ingredients().entrySet()) {
                        Grain grain = (Grain) entry.getKey();
                        if (!barn.contains(grain, entry.getValue())) {
                            enough = false;
                            break;
                        }
                    }

                    if (enough) {
                        for (var entry : recipe.ingredients().entrySet()) {
                            Grain grain = (Grain) entry.getKey();
                            if (!barn.get(grain, entry.getValue())) {
                                throw new RuntimeException("Cannot get grain from storage");
                            }

                            cooker.put(grain, entry.getValue());
                        }

                        Food meal = cooker.cook(person, recipe);
                        person.eat(meal);
                        System.out.printf("День %.1f. Приготовил и съел %s, состояние: %s%n", person.getLifetime(), meal.name(), person.getState());
                        ate = true;
                        break;
                    }
                }

                if (!ate)
                    break;
            }

            person.advanceTime(0.4f);
        }
    }
}
