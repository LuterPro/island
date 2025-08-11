package models.island;


import models.animals.Animal;
import models.plants.Plant;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Location {
    private static final Logger logger = LoggerFactory.getLogger(Location.class);

    private final int x;
    private final int y;
    private final List<Animal> animals;
    private final List<Plant> plants;
    private final Lock lock;

    public Location(int x, int y) {
        this.x = x;
        this.y = y;
        this.animals = new ArrayList<>();
        this.plants = new ArrayList<>();
        this.lock = new ReentrantLock();
        logger.debug("Created new location at ({}, {})", x, y);
    }

    public boolean addAnimal(Animal animal) {
        lock.lock();
        try {
            if (animals.size() < animal.getMaxOnCell()) {
                animals.add(animal);
                animal.setLocation(this);
                logger.debug("Added {} to location ({}, {})",
                        animal.getClass().getSimpleName(), x, y);
                return true;
            }
            logger.debug("Failed to add {} to location ({}, {}): max capacity reached",
                    animal.getClass().getSimpleName(), x, y);
            return false;
        } finally {
            lock.unlock();
        }
    }

    public void removeAnimal(Animal animal) {
        lock.lock();
        try {
            if (animals.remove(animal)) {
                logger.debug("Removed {} from location ({}, {})",
                        animal.getClass().getSimpleName(), x, y);
            }
        } finally {
            lock.unlock();
        }
    }

    public boolean addPlant(Plant plant) {
        lock.lock();
        try {
            plants.add(plant);
            logger.debug("Added plant to location ({}, {})", x, y);
            return true;
        } finally {
            lock.unlock();
        }
    }

    public void removePlant(Plant plant) {
        lock.lock();
        try {
            if (plants.remove(plant)) {
                logger.debug("Removed plant from location ({}, {})", x, y);
            }
        } finally {
            lock.unlock();
        }
    }

    public List<Animal> getAnimals() {
        lock.lock();
        try {
            return new ArrayList<>(animals);
        } finally {
            lock.unlock();
        }
    }

    public List<Plant> getPlants() {
        lock.lock();
        try {
            return new ArrayList<>(plants);
        } finally {
            lock.unlock();
        }
    }

    public void setLocation(Location location) {
        if (location == null) {
            logger.warn("Attempt to set null location");
            return;
        }
    }
}