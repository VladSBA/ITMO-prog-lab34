package lab34.cultivation;

import java.util.Map;

/**
 * Всё, что можно посадить на поле Field.
 */
public interface Plantable {
    Map.Entry<Plant, Float> grow();
}
