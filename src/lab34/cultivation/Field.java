package lab34.cultivation;

import lab34.NotEnoughSpaceException;
import lab34.SpaceHolder;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Поле, на котором можно выращивать растения
 */
public class Field extends SpaceHolder {
    private final float yieldFactor;
    // LinkedHashMap: порядок сбора урожая не зависит от запуска
    private final Map<Plantable, Float> crops = new LinkedHashMap<>();

    public Field(float yieldFactor, float volume) {
        super(volume);
        this.yieldFactor = yieldFactor;
    }

    @Override
    public String getName() {
        return "Поле";
    }

    public void plant(Plantable plantable, float amount) throws NotEnoughSpaceException {
        occupy(amount);
        crops.merge(plantable, amount, Float::sum);
    }

    public YieldStatus yield(PlantStorage target) {
        for (Map.Entry<Plantable, Float> planted : crops.entrySet()) {
            Map.Entry<Plant, Float> yieldPart = planted.getKey().grow();
            float amount = yieldPart.getValue() * planted.getValue() * yieldFactor;
            System.out.printf("Выросло %.1f бушелей: %s%n", amount, yieldPart.getKey());

            try {
                target.put(yieldPart.getKey(), amount);
                release(planted.getValue());
            } catch (NotEnoughSpaceException e) {
                release(e.getAvailable() / yieldFactor);
                putRemainder(target, yieldPart.getKey(), e.getAvailable());
                crops.clear();
                return YieldStatus.NOT_ENOUGH_SPACE;
            }
        }

        releaseAll();
        crops.clear();
        return YieldStatus.OK;
    }

    /** Кладёт в хранилище ровно столько, сколько там свободно. Ошибки места тут быть не может. */
    private static void putRemainder(PlantStorage target, Plant plant, float free) {
        try {
            target.put(plant, free);
        } catch (NotEnoughSpaceException impossible) {
            throw new IllegalStateException("Остаток обязан помещаться в хранилище", impossible);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        Field field = (Field) o;
        return Float.compare(yieldFactor, field.yieldFactor) == 0 && crops.equals(field.crops);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), yieldFactor, crops);
    }

    @Override
    public String toString() {
        return String.format("Field{%s, yieldFactor=%.2f, crops=%s}", super.toString(), yieldFactor, crops);
    }

    public enum YieldStatus {
        OK,
        NOT_ENOUGH_SPACE
    }
}
