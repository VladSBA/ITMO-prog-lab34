package lab34;

import lab34.Cooking.BurnedFoodException;
import lab34.Cooking.Cooker;
import lab34.Cooking.Food;
import lab34.Cooking.Recipe;
import lab34.cultivation.Field;
import lab34.cultivation.Grain;
import lab34.cultivation.Plant;
import lab34.cultivation.PlantStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

/**
 * Симуляция, где происходят все действия.
 */
public class Simulation {
    private static final float FIELD_VOLUME = 11f;
    private static final float BARN_VOLUME = 42f;

    // базовые объёмы посева, отклоняются случайно
    private static final float BARLEY_SEED = 6.7f;
    private static final float RICE_SEED = 4.2f;

    // нашествие крыс на амбар: шанс за шаг и максимальная потеря
    private static final float RAID_CHANCE = 0.003f;
    private static final float RAID_MAX_LOSS = 0.3f;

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


    private final Random random;
    private final Person person;
    private final Cooker cooker;
    private final PlantStorage barn;
    private final Field field;

    public Simulation(float yieldFactor, Random random) {
        this.random = random;
        // персонаж и печь генерируются случайно
        person = new Person(2f + random.nextFloat(), 0.8f + 0.4f * random.nextFloat());
        cooker = new Cooker(0.8f + 0.4f * random.nextFloat(),
                0.85f + 0.15f * random.nextFloat(),
                0.07f * random.nextFloat(),
                random);
        barn = new GrainStorage(BARN_VOLUME);
        field = new Field(yieldFactor, FIELD_VOLUME);

        System.out.println(person);
        System.out.println(cooker);
        System.out.println(field);
    }

    public void simulateCultivation() {
        plant(Grain.BARLEY, BARLEY_SEED * seedVariation());
        plant(Grain.RICE, RICE_SEED * seedVariation());

        Field.YieldStatus yieldStatus = field.yield(barn);
        if (yieldStatus == Field.YieldStatus.NOT_ENOUGH_SPACE) {
            System.out.println("Для всего зерна не хватило места");
        } else {
            System.out.println("Для всего зерна хватило места");
        }
    }

    /** Сеет зерно; если на поле не хватает места, сеет сколько влезает */
    private void plant(Grain grain, float amount) {
        try {
            field.plant(grain, amount);
            System.out.printf("Посеяно %.2f бушелей: %s%n", amount, grain);
        } catch (NotEnoughSpaceException e) {
            System.out.println(e.getMessage());
            if (e.getAvailable() > 0) {
                plant(grain, e.getAvailable()); // ровно столько влезает, повторного исключения не будет
            }
        }
    }

    private float seedVariation() {
        return 0.85f + 0.3f * random.nextFloat();
    }

    public void simulateLife() {
        while (person.isAlive()) {
            while (person.isAlive() && person.getState().compareTo(Person.State.NORMAL) >= 0) {
                Optional<Recipe> recipe = findAvailableRecipe();
                if (recipe.isEmpty())
                    break;
                cookAndEat(recipe.get());
            }

            if (!person.isAlive())
                break;

            person.advanceTime(0.4f);
            maybeRatRaid();
        }
        System.out.printf("Еды хватило на %.2f дней%n", person.getLifetime());
    }

    private Optional<Recipe> findAvailableRecipe() {
        return recipes.stream().filter(this::hasIngredients).findFirst();
    }

    private boolean hasIngredients(Recipe recipe) {
        return recipe.ingredients().entrySet().stream()
                .allMatch(e -> e.getKey() instanceof Plant plant && barn.contains(plant, e.getValue()));
    }

    private void cookAndEat(Recipe recipe) {
        for (var entry : recipe.ingredients().entrySet()) {
            if (!(entry.getKey() instanceof Plant plant) || !barn.get(plant, entry.getValue())) {
                throw new IllegalStateException("Не удалось достать %s из амбара".formatted(entry.getKey()));
            }
            cooker.put(entry.getKey(), entry.getValue());
        }

        try {
            Food meal = cooker.cook(person, recipe);
            if (!person.isAlive()) {
                System.out.printf("День %.1f. Умер, пока готовил: %s%n", person.getLifetime(), meal.name());
                return;
            }
            person.eat(meal);
            System.out.printf("День %.1f. Приготовил и съел %s, состояние: %s%n", person.getLifetime(), meal.name(), person.getState());
        } catch (BurnedFoodException e) {
            System.out.printf("День %.1f. %s%n", person.getLifetime(), e.getMessage());
        }
    }

    private void maybeRatRaid() {
        if (random.nextFloat() >= RAID_CHANCE)
            return;

        Grain[] grains = Grain.values();
        Grain target = grains[random.nextInt(grains.length)];
        float loss = Math.min(RAID_MAX_LOSS * random.nextFloat(), barn.amountOf(target));
        if (loss > 0 && barn.get(target, loss)) {
            System.out.printf("День %.1f. Крысы утащили %.2f бушелей: %s%n", person.getLifetime(), loss, target);
        }
    }
}
