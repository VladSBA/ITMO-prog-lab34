package lab34;

import java.util.Random;

public class Main {

    public static void main(String[] args) {
        Random random = new Random();

        float yieldFactor = 0.5f + 1.5f * random.nextFloat();
        System.out.printf("Коэффициент урожайности: %.2f%n", yieldFactor);

        Simulation simulation = new Simulation(yieldFactor, random);
        simulation.simulateCultivation();
        simulation.simulateLife();
    }


}
