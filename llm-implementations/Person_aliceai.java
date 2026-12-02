private static final float HUNGER_RATE = 1f; // сколько сытости теряется за сутки

public void advanceTime(float days) {
    if (getState() == State.DEAD) {
        return; // мёртвый не стареет и не голодает
    }

    lifetime += days;
    satiety -= HUNGER_RATE * days;

    if (satiety < DEATH_SATIETY) {
        satiety = DEATH_SATIETY;
    }
}
