public void advanceTime(float days) {
    if (days <= 0) return;
    if (getState() == State.DEAD) return;   // мёртвый не стареет и не голодает

    // сколько дней осталось до порога смерти при текущей сытости
    float daysUntilDeath = satiety - DEATH_SATIETY;

    if (days < daysUntilDeath) {
        satiety -= days;
        lifetime += days;
    } else {
        // умирает внутри интервала — засчитываем только прожитое время
        satiety = DEATH_SATIETY;
        lifetime += daysUntilDeath;
    }
}
