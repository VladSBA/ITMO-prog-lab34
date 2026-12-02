package lab34.Cooking;

import java.util.Map;

public record Recipe(Map<Cookable, Float> ingredients, float time, Food result) {

}
