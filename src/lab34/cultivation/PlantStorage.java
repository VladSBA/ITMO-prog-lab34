package lab34.cultivation;

import lab34.NotEnoughSpaceException;

/**
 * Всё, что может быть использовано для хранения растений
 */
public interface PlantStorage {
    void put(Plant plant, float amount) throws NotEnoughSpaceException;

    boolean get(Plant plant, float amount);

    float getAvailableSpace();

    float amountOf(Plant plant);

    default boolean contains(Plant plant, float amount) {
        return amountOf(plant) >= amount;
    }
}
