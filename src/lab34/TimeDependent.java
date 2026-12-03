package lab34;

/**
 * Всё, на что влияет течение времени (персонаж, который готовит или голодает).
 * Нужен, чтобы Cooker не зависел от конкретного класса Person (DIP).
 */
public interface TimeDependent {
    void advanceTime(float days);
}
