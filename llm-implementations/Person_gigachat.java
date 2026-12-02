public void advanceTime(float days) {
    if (days <= 0f || satiety <= DEATH_SATIETY) {
        return;
    }

    float newSatiety = satiety - days;
    if (newSatiety <= DEATH_SATIETY) {
        // умирает внутри интервала: в время жизни идут только прожитые дни
        lifetime += satiety - DEATH_SATIETY;
        satiety = DEATH_SATIETY;
    } else {
        lifetime += days;
        satiety = newSatiety;
    }
}