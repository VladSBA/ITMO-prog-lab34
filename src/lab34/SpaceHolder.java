package lab34;

import java.util.Objects;

/**
 * Базовый класс для всего, что имеет ограниченный объём (поле, амбар).
 */
public abstract class SpaceHolder {
    private final float volume;
    private float current;

    protected SpaceHolder(float volume) {
        if (!(volume > 0)) {
            throw new IllegalArgumentException("Объём должен быть положительным: " + volume);
        }
        this.volume = volume;
        this.current = 0;
    }

    public abstract String getName();

    public float getVolume() {
        return volume;
    }

    public float getAvailableSpace() {
        return volume - current;
    }

    protected void occupy(float amount) throws NotEnoughSpaceException {
        checkAmount(amount);
        if (getAvailableSpace() < amount) {
            throw new NotEnoughSpaceException(getName(), amount, getAvailableSpace());
        }
        current += amount;
    }

    protected void release(float amount) {
        checkAmount(amount);
        current = Math.max(0f, current - amount);
    }

    protected void releaseAll() {
        current = 0;
    }

    private static void checkAmount(float amount) {
        if (!(amount >= 0)) {
            throw new IllegalArgumentException("Количество не может быть отрицательным: " + amount);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SpaceHolder that = (SpaceHolder) o;
        return Float.compare(volume, that.volume) == 0 && Float.compare(current, that.current) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(volume, current);
    }

    @Override
    public String toString() {
        return String.format("%s{volume=%.2f, current=%.2f}", getName(), volume, current);
    }
}
