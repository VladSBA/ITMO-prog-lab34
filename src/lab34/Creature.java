package lab34;

import lab34.Cooking.Food;

import java.util.Objects;

/**
 * Базовый класс живых существ. Person наследуется от него
 */
public abstract class Creature implements TimeDependent {
    private float lifetime;

    protected Creature() {
        lifetime = 0;
    }

    public abstract boolean isAlive();

    public abstract void eat(Food food);

    public float getLifetime() {
        return lifetime;
    }

    protected void addLifetime(float days) {
        lifetime += days;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Float.compare(lifetime, ((Creature) o).lifetime) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(lifetime);
    }
}
