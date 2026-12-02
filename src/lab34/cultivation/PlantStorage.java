package lab34.cultivation;

public interface PlantStorage {
    void put(Plant plant, float amount);
    boolean get(Plant plant, float amount);
    float getAvailableSpace();

}
