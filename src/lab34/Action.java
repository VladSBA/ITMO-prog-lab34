package lab34;

import java.util.Objects;

public class Action {
    private final float time;
    private final float consumption;
    private final String name;

    public Action(float time, float consumption, String name) {
        this.time = time;
        this.consumption = consumption;
        this.name = name;
    }

    public void perform(Person performer) {
        Objects.requireNonNull(performer, "action");
        if (!performer.isAlive())
            throw new IllegalStateException("Мёртвый не может выполнять действия");

        performer.advanceTime(getTime());
        performer.consumeSatiety(consumption);

        System.out.printf("День %.1f. Выполнил действие %s, состояние: %s%n", performer.getLifetime(), name, performer.getState());
    }

    public float getTime() {
        return time;
    }

    public float getConsumption() {
        return consumption;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false; // не instanceof: иначе equals ломается для наследников
        Action action = (Action) o;
        return Float.compare(time, action.time) == 0 && Float.compare(consumption, action.consumption) == 0 && Objects.equals(name, action.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(time, consumption, name);
    }

    @Override
    public String toString() {
        return "Action{" +
                "time=" + time +
                ", consumption=" + consumption +
                ", name='" + name + '\'' +
                '}';
    }
}
