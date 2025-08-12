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
    private Island island;
    private final int x;
    private final int y;
    private final List<Animal> animals;
    private final List<Plant> plants;
    private final Lock lock;

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    //Создаем локацию на острове
    public Location(Island island, int x, int y) {
        this.island = island;
        this.x = x;
        this.y = y;
        this.animals = new ArrayList<>();
        this.plants = new ArrayList<>();
        this.lock = new ReentrantLock();
//        logger.debug("Создана локация ({}, {})", x, y);
    }

    public Island getIsland() {
        return island;
    }

    //Добавляем новое животное, если можно
    public boolean addAnimal(Animal animal) {
        lock.lock();
        try {
            if (animals.size() < animal.getMaxOnCell()) {
                animals.add(animal);
                animal.setLocation(this);
//                logger.debug("{} добавлен в локацию ({}, {})",
//                        animal.getClass().getSimpleName(), x, y);
                return true;
            }
            logger.debug("Не удалось добавить {} в локацию ({}, {}): достигнуто максимальное количество",
                    animal.getClass().getSimpleName(), x, y);
            return false;
        } finally {
            lock.unlock();
        }
    }

    //Удаляем животное из локации
    public void removeAnimal(Animal animal) {
        lock.lock();
        try {
            if (animals.remove(animal)) {
//                logger.debug("{} удален из локации ({}, {})",
//                        animal.getClass().getSimpleName(), x, y);
            }
        } finally {
            lock.unlock();
        }
    }

    public void addPlant(Plant plant) {
        lock.lock();
        try {
            plants.add(plant);
//            logger.debug("Растение выросло в локации ({}, {})", x, y);
        } finally {
            lock.unlock();
        }
    }

    public void removePlant(Plant plant) {
        lock.lock();
        try {
            if (plants.remove(plant)) {
                logger.debug("Растение погибло в локации ({}, {})", x, y);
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
}