package lab34.cultivation;

import java.util.Map;

/**
 * Зерно: рис и ячмень
 */
public enum Grain implements Plant, Plantable {
    RICE(5f, "рис"),
    BARLEY(3f, "ячмень");

    private final float factor;
    private final String title;

    Grain(float factor, String title) {
        this.factor = factor;
        this.title = title;
    }

    @Override
    public Map.Entry<Plant, Float> grow() {
        return Map.entry(this, factor);
    }

    @Override
    public String toString() {
        return title;
    }
}
