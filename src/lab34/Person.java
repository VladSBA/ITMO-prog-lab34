package lab34;

import lab34.Cooking.Food;

public class Person {
    private static final float DEATH_SATIETY = -5f;

    private float satiety;
    private float lifetime;

    public Person(float satiety) {
        this.satiety = satiety;
        lifetime = 0;
    }

    public void advanceTime(float days) {
        if (getState() == State.DEAD)
            return;

        float prevSatiety = satiety;
        satiety -= days;

        if (getState() == State.DEAD) {
            float curLifetime = Math.max(0f, Math.min(days, prevSatiety - DEATH_SATIETY));
            lifetime += curLifetime;
        } else {
            lifetime += days;
        }
    }

    public void eat(Food food) {
        satiety = Math.min(satiety + food.satiety(), 3);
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

    public float getLifetime() {
        return lifetime;
    }
}
