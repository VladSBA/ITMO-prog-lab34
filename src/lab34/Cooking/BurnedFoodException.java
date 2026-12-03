package lab34.Cooking;

/**
 * Непроверяемое исключение: блюдо сгорело, продукты потеряны.
 * Бросается случайно, с вероятностью, зависящей от Cooker.
 */
public class BurnedFoodException extends RuntimeException {
    private final String dishName;

    public BurnedFoodException(String dishName) {
        super();
        this.dishName = dishName;
    }

    public String getDishName() {
        return dishName;
    }

    @Override
    public String getMessage() {
        return "Блюдо «" + dishName + "» сгорело, продукты пропали";
    }
}
