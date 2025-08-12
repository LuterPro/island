package models.animals;

import models.animals.herbivore.Herbivore;
import models.animals.omnivore.Duck;
import models.animals.predators.Predator;
import models.island.Location;
import settings.Settings;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class Animal implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(Animal.class);

    protected double weight;
    protected int maxOnCell;
    protected int speed;
    protected double foodForSatiety;
    protected double satiety;
    protected Location location;
    protected boolean alive;

    public Animal(double weight, int maxOnCell, int speed, double foodForSatiety) {
        this.weight = weight;
        this.maxOnCell = maxOnCell;
        this.speed = speed;
        this.foodForSatiety = foodForSatiety;
        this.satiety = foodForSatiety * 0.5;
        this.alive = true;
    }

    public abstract void eat();

    public void move() {
        if (isDead()) return;

        int steps = ThreadLocalRandom.current().nextInt(0, speed + 1);
        for (int i = 0; i < steps; i++) {
            Location newLocation = findNewLocation();
            if (newLocation != null && newLocation.addAnimal(this)) {
                location.removeAnimal(this);
                location = newLocation;
            }
        }
    }

    protected Location findNewLocation() {
        // Logic to find new location
        return null;
    }

    public void reproduce() {
        if (isDead()) return;

        Location currentLocation = getLocation();
        if (currentLocation == null) return;

        List<Animal> sameSpecies = currentLocation.getAnimals().stream()
                .filter(a -> a.getClass().equals(this.getClass()))
                .filter(a -> a != this)
                .toList();

        boolean canReproduce = sameSpecies.size() >= 2 &&
                currentLocation.getAnimals().size() < getMaxOnCell() &&
                ThreadLocalRandom.current().nextDouble() < 0.5;

        if (canReproduce) {
            try {
                Animal offspring = this.getClass().getDeclaredConstructor().newInstance();
                currentLocation.addAnimal(offspring);
            } catch (Exception e) {
                logger.error("Error creating offspring", e);
            }
        }
    }

    public boolean isAlive() {
        return alive;
    }

    public boolean isDead() {
        return !alive;
    }

    public void die() {
        if (isDead()) return;

        if (satiety <= 0) {
            alive = false;
            if (location != null) {
                location.removeAnimal(this);
            }
        }
    }

    public boolean isOmnivore() {
        return this instanceof Duck; // Или создать интерфейс Omnivore
    }

    public boolean isPredator() {
        return this instanceof Predator;
    }

    public boolean isHerbivore() {
        return this instanceof Herbivore;
    }

    @Override
    public void run() {
        if (isDead()) return;

        eat();
        move();
        reproduce();
        satiety -= Settings.getInstance().getAnimalEnergyConsumption();
        die();
    }

    public double getWeight() {
        return weight;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public double getSatiety() {
        return satiety;
    }

    public void setSatiety(double satiety) {
        this.satiety = satiety;
    }

    public double getFoodForSatiety() {
        return foodForSatiety;
    }

    public int getMaxOnCell() {
        return maxOnCell;
    }
}