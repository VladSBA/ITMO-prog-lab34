package lab34;

import lab34.Cooking.*;
import lab34.cultivation.Field;
import lab34.cultivation.Grain;
import lab34.cultivation.Plant;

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

    // Ограничения на количество дополнительных действий.
    private static final int MIN_MAX_EXTRA_ACTIONS = 0;
    private static final int MAX_MAX_EXTRA_ACTIONS = 3;

    private static final ArrayList<Recipe> RECIPES = new ArrayList<>(List.of(
            new Recipe(Map.of(Grain.RICE, 0.05f), 60f / 1440, new Food(0.90f, "Рисовый хлеб")),
            new Recipe(Map.of(Grain.BARLEY, 0.05f), 70f / 1440, new Food(0.87f, "Ячменный хлеб")),
            new Recipe(Map.of(Grain.RICE, 0.025f, Grain.BARLEY, 0.025f), 75f / 1440, new Food(0.84f, "Хлеб «дружба»")),
            new Recipe(Map.of(Grain.RICE, 0.02f), 12f / 1440, new Food(0.34f, "Рисовая лепёшка")),
            new Recipe(Map.of(Grain.BARLEY, 0.02f), 12f / 1440, new Food(0.32f, "Ячменная лепёшка")),
            new Recipe(Map.of(Grain.RICE, 0.01f, Grain.BARLEY, 0.01f), 15f / 1440, new Food(0.29f, "Лепёшка «дружба»")),
            new Recipe(Map.of(Grain.RICE, 0.03f), 20f / 1440, new Food(0.54f, "Рисовая каша")),
            new Recipe(Map.of(Grain.BARLEY, 0.03f), 25f / 1440, new Food(0.51f, "Ячменная каша")),
            new Recipe(Map.of(Grain.RICE, 0.015f, Grain.BARLEY, 0.015f), 35f / 1440, new Food(0.49f, "Каша «дружба»"))
    ));

    private static final ArrayList<Action> MAIN_ACTIONS = new ArrayList<>(List.of(
            new Action(8f / 24, 0.5f, "Лесозаготовки"),
            new Action(8f / 24, 0.5f, "Прочие работы"),
            new Action(6f / 24, 0.4f, "Ремонтные работы"),
            new Action(9f / 24, 0.3f, "Заготовка зерна")
    ));
    private static final ArrayList<Action> EXTRA_ACTIONS = new ArrayList<>(List.of(
            new Action(1.5f / 24, 0.08f, "Уборка"),
            new Action(2f / 24, 0.12f, "Хозяйственные работы"),
            new Action(2f / 24, 0f, "Наблюдение за окружающей обстановкой")
    ));

    private final Random random;
    private final Person person;
    private final Cooker cooker;
    private final GrainStorage barn;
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

    /**
     * Сеет зерно; если на поле не хватает места, сеет сколько влезает
     */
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
            float dayTime = 1f;

            dayTime = cookAndEatWhileWanted(dayTime);
            dayTime = performMainAction(dayTime);
            if (!person.isAlive())
                break;
            dayTime = cookAndEatWhileWanted(dayTime);
            dayTime = performExtraActions(dayTime);
            if (!person.isAlive())
                break;
            dayTime = cookAndEatWhileWanted(dayTime);
            sleep((float) (Math.ceil(person.getLifetime()) - person.getLifetime()));

            maybeRatRaid();

            System.out.printf("День %.0f закончился. Осталось: %s%n", person.getLifetime(), barn.getInventory());
        }
        System.out.printf("Еды хватило на %.2f дней%n", person.getLifetime());
    }

    private float performMainAction(float dayTime) {
        Action action = MAIN_ACTIONS.get(random.nextInt(MAIN_ACTIONS.size()));
        action.perform(person);
        return dayTime - action.getTime();
    }

    private float performExtraActions(float dayTime) {
        int maxExtraActions = random.nextInt(MIN_MAX_EXTRA_ACTIONS, MAX_MAX_EXTRA_ACTIONS + 1);
        int extraActionsCount = 0;
        while (extraActionsCount++ < maxExtraActions && person.isAlive() && person.getState().compareTo(Person.State.NORMAL) <= 0 && dayTime >= 10f / 24) {
            Action action = EXTRA_ACTIONS.get(random.nextInt(EXTRA_ACTIONS.size()));
            if (dayTime - action.getTime() < 7f / 24)
                break;
            action.perform(person);

            dayTime -= action.getTime();
        }

        return dayTime;
    }

    private void sleep(float dayTime) {
        Action action = new Action(dayTime, 0f, "Сон");
        action.perform(person);
    }

    private float cookAndEatWhileWanted(float dayTime) {
        while (person.isAlive() && person.getState().compareTo(Person.State.NORMAL) >= 0 && dayTime > 0f) {
            Optional<Recipe> recipe = findAvailableRecipe();
            if (recipe.isEmpty())
                break;

            CookAndEatAction action = new CookAndEatAction(cooker, recipe.get(), barn);
            action.perform(person);

            dayTime -= recipe.get().time();
        }

        return dayTime;
    }

    private Optional<Recipe> findAvailableRecipe() {
        return RECIPES.stream().filter(this::hasIngredients).findFirst();
    }

    private boolean hasIngredients(Recipe recipe) {
        return recipe.ingredients().entrySet().stream()
                .allMatch(e -> e.getKey() instanceof Plant plant && barn.contains(plant, e.getValue()));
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
