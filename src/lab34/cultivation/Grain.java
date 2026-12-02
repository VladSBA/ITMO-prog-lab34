package lab34.cultivation;

import java.util.Map;

public enum Grain implements Plant, Plantable {
    RICE(5f),
    BARLEY(3f);

    private final float factor;

    Grain(float factor) { this.factor = factor; }

    @Override
    public Map.Entry<Plant, Float> grow() {
        return Map.entry(this, factor);
    }
}
