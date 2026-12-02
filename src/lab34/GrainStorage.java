package lab34;

import lab34.cultivation.Grain;
import lab34.cultivation.Plant;
import lab34.cultivation.PlantStorage;

import java.util.HashMap;

public class GrainStorage implements PlantStorage {
    private final float volume;
    private float current;
    private final HashMap<Grain, Float> inventory;

    public GrainStorage(float volume) {
        this.volume = volume;
        current = 0;
        inventory = new HashMap<>();
    }

    @Override
    public void put(Plant plant, float amount) {
        put((Grain) plant, amount);
    }

    @Override
    public boolean get(Plant plant, float amount) {
        if (plant instanceof Grain grain && inventory.containsKey(plant)) {
            inventory.replace(grain, inventory.get(grain) -  amount);
            return true;
        }
        return false;
    }

    public float getAvailableSpace() {
        return volume - current;
    }

    public void put(Grain grain, float amount) {
        if (getAvailableSpace() < amount) {
            throw new NotEnoughSpaceException("Amount cannot be greater than available space");
        }

        current += amount;
        if (inventory.containsKey(grain)) {
            inventory.replace(grain, inventory.get(grain) + amount);
        } else {
            inventory.put(grain, amount);
        }
    }

    public boolean contains(Grain grain, float amount) {
        return inventory.containsKey(grain) && inventory.get(grain) >= amount;
    }

}
