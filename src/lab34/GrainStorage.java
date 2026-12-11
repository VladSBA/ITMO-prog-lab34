package lab34;

import lab34.cultivation.Grain;
import lab34.cultivation.Plant;
import lab34.cultivation.PlantStorage;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Зернохранилище, амбар.
 */
public class GrainStorage extends SpaceHolder implements PlantStorage {
    private final Map<Grain, Float> inventory;

    public GrainStorage(float volume) {
        super(volume);
        inventory = new EnumMap<>(Grain.class);
    }

    @Override
    public String getName() {
        return "Амбар";
    }

    @Override
    public void put(Plant plant, float amount) throws NotEnoughSpaceException {
        if (!(plant instanceof Grain grain)) {
            throw new IllegalArgumentException("Амбар хранит только зерно, а не: " + plant);
        }
        put(grain, amount);
    }

    public void put(Grain grain, float amount) throws NotEnoughSpaceException {
        occupy(amount);
        inventory.merge(grain, amount, Float::sum);
    }

    public Map<Grain, Float> getInventory() {
        return new EnumMap<>(inventory); // копия, порядок по объявлению enum
    }

    @Override
    public boolean get(Plant plant, float amount) {
        if (plant instanceof Grain grain && contains(grain, amount)) {
            inventory.replace(grain, inventory.get(grain) - amount);
            release(amount);
            return true;
        }
        return false;
    }

    @Override
    public float amountOf(Plant plant) {
        return inventory.getOrDefault(plant, 0f);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        return inventory.equals(((GrainStorage) o).inventory);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), inventory);
    }

    @Override
    public String toString() {
        return "GrainStorage{" + super.toString() + ", inventory=" + inventory + "}";
    }
}
