package lab34;

/**
 * Проверяемое исключение: в хранилище или на поле не хватает места.
 */
public class NotEnoughSpaceException extends Exception {
    private final String place;
    private final float required;
    private final float available;

    public NotEnoughSpaceException(String place, float required, float available) {
        super();
        this.place = place;
        this.required = required;
        this.available = available;
    }

    public float getRequired() {
        return required;
    }

    public float getAvailable() {
        return available;
    }

    @Override
    public String getMessage() {
        return String.format("В месте «%s» не хватает места: нужно %.2f, доступно %.2f", place, required, available);
    }
}
