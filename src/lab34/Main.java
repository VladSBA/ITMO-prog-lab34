package lab34;

public class Main {

    static void main() {
        float yieldFactor = (float) (1.5 * Math.random() + 0.5);
        System.out.printf("Коэффициент урожайности: %.2f%n", yieldFactor);

        Simulation simulation = new Simulation(yieldFactor);
        simulation.simulateCultivation();
        simulation.simulateLife();
    }


}
