package lab34.cultivation;

import lab34.NotEnoughSpaceException;

import java.util.HashMap;
import java.util.Map;

public class Field {
    private final float yieldFactor;
    private final float volume;
    private float current;
    private final HashMap<Plantable, Float> crops = new HashMap<>();

    public Field(float yieldFactor, float volume) {
        this.yieldFactor = yieldFactor;
        this.volume = volume;
        current = 0;
    }

    public float getAvailableSpace() {
        return volume - current;
    }

    public void plant(Plantable plantable, float amount) {
        if (getAvailableSpace() < amount) {
            throw new NotEnoughSpaceException("Amount cannot be greater than available space");
        }

        current += amount;
        if (crops.containsKey(plantable)) {
            crops.replace(plantable, crops.get(plantable) + amount);
        }
        else {
            crops.put(plantable, amount);
        }
    }

    public YieldStatus yield(PlantStorage target) {
        for (Map.Entry<Plantable, Float> planted : crops.entrySet()) {
            Map.Entry<Plant, Float> yieldPart = planted.getKey().grow();
            float amount = yieldPart.getValue() * planted.getValue() * yieldFactor;
            System.out.printf("Выросло %.1f бушелей %s%n", amount, yieldPart.getKey());

            try {
                target.put(yieldPart.getKey(), amount);
                current -= planted.getValue();
            } catch (NotEnoughSpaceException e) {
                current -= target.getAvailableSpace() / yieldFactor;
                target.put(yieldPart.getKey(), target.getAvailableSpace());
                return YieldStatus.NOT_ENOUGH_SPACE;
            }
        }

        current = 0;
        return YieldStatus.OK;
    }

    public enum YieldStatus {
        OK,
        NOT_ENOUGH_SPACE
    }
}
