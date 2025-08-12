package models.animals.predators;

import models.animals.Animal;
import models.island.Location;
import settings.Settings;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public abstract class Predator extends Animal {

    public Predator(double weight, int maxOnCell, int speed, double foodForSatiety) {
        super(weight, maxOnCell, speed, foodForSatiety);
    }

    @Override
    public void eat() {
        if (!isAlive()) return;

        Location currentLocation = getLocation();
        if (currentLocation == null) return;

        List<Animal> potentialPrey = currentLocation.getAnimals().stream()
                .filter(animal -> animal != this)
                .filter(animal -> animal.getWeight() <= this.getWeight() * 2)
                .toList();

        if (!potentialPrey.isEmpty()) {
            Animal prey = potentialPrey.get(ThreadLocalRandom.current().nextInt(potentialPrey.size()));
            String predatorType = this.getClass().getSimpleName();
            String preyType = prey.getClass().getSimpleName();

            double probability = Settings.getInstance()
                    .getEatingProbability(predatorType, preyType);

            if (ThreadLocalRandom.current().nextDouble() < probability) {
                double eaten = Math.min(prey.getWeight(), getFoodForSatiety() - getSatiety());
                setSatiety(getSatiety() + eaten);
                prey.die();
            }
        }
    }

    protected abstract double getPreyProbability(Class<? extends Animal> preyClass);
}