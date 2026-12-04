package lab34;

import lab34.Cooking.Food;

import java.util.Objects;

/**
 * Класс человека/персонажа. Может выполнять различные действия.
 * Имеет состояние.
 */
public class Person extends Creature {
    private static final float DEATH_SATIETY = -5f;
    private static final float MAX_SATIETY = 3f;

    private float satiety;
    private final float hungerRate; // насколько быстро персонаж проголодается

    public Person(float satiety) {
        this(satiety, 1f);
    }

    public Person(float satiety, float hungerRate) {
        if (!(hungerRate > 0)) {
            throw new IllegalArgumentException("Скорость голода должна быть положительной: " + hungerRate);
        }
        this.satiety = satiety;
        this.hungerRate = hungerRate;
    }

    public void consumeSatiety(float amount) {
        if (!(amount >= 0))
            throw new IllegalArgumentException("Количество потребляемой сытости должно быть неотрицательным: " + amount);
        satiety = Math.max(satiety - amount, DEATH_SATIETY);
    }

    @Override
    public void advanceTime(float days) {
        if (!(days >= 0)) {
            throw new IllegalArgumentException("Время не может идти назад: " + days);
        }
        if (!isAlive())
            return;

        float prevSatiety = satiety;
        satiety -= days * hungerRate;

        if (!isAlive()) {
            float daysToDeath = (prevSatiety - DEATH_SATIETY) / hungerRate;
            addLifetime(Math.max(0f, Math.min(days, daysToDeath)));
        } else {
            addLifetime(days);
        }
    }

    @Override
    public void eat(Food food) {
        Objects.requireNonNull(food, "food");
        if (!isAlive()) {
            throw new IllegalStateException("Мёртвый не может есть");
        }
        satiety = Math.min(satiety + food.satiety(), MAX_SATIETY);
    }

    @Override
    public boolean isAlive() {
        return getState() != State.DEAD;
    }

    public State getState() {
        if (satiety >= 2f) return State.BLOATED;
        if (satiety > 1.5f) return State.STUFFED;
        if (satiety >= 1f) return State.SATISFIED;
        if (satiety >= 0f) return State.NORMAL;
        if (satiety > -1f) return State.HUNGRY;
        if (satiety > DEATH_SATIETY) return State.STARVING;
        return State.DEAD;
    }

    public enum State {
        BLOATED,
        STUFFED,
        SATISFIED,
        NORMAL,
        HUNGRY,
        STARVING,
        DEAD
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        Person person = (Person) o;
        return Float.compare(satiety, person.satiety) == 0
                && Float.compare(hungerRate, person.hungerRate) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), satiety, hungerRate);
    }

    @Override
    public String toString() {
        return String.format("Person{state=%s, satiety=%.2f, hungerRate=%.2f, lifetime=%.2f}",
                getState(), satiety, hungerRate, getLifetime());
    }
}
