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
        return switch (Float.valueOf(satiety)) {
            case Float s when s >= 2f -> State.BLOATED;
            case Float s when s > 1.5f -> State.STUFFED;
            case Float s when s >= 1f -> State.SATISFIED;
            case Float s when s >= 0f -> State.NORMAL;
            case Float s when s > -1f -> State.HUNGRY;
            case Float s when s > DEATH_SATIETY -> State.STARVING;
            default -> State.DEAD;
        };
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
