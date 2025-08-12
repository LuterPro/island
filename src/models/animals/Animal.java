package models.animals;

import models.animals.herbivore.Herbivore;
import models.animals.predators.Predator;
import models.factorys.AnimalFactory;
import models.island.Island;
import models.island.Location;
import settings.AnimalSettings;
import settings.Settings;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static models.factorys.AnimalFactory.createAnimal;

/**
 * Абстрактный класс, для животных.
 */
public abstract class Animal implements Runnable {
    public static final Logger logger = LoggerFactory.getLogger(Animal.class);

    protected double weight;
    protected int maxOnCell;
    protected int speed;
    protected double foodForSatiety;
    protected double satiety;
    protected Location location;
    protected boolean alive;

    /**
     * Конструктор животного
     * weight - вес животного
     * maxOnCell - максимальное количество на клетке
     * speed - скорость перемещения
     * foodForSatiety - количество пищи для насыщения
     * alive - признак существования животного
     */
    public Animal(double weight, int maxOnCell, int speed, double foodForSatiety) {
        this.weight = weight;
        this.maxOnCell = maxOnCell;
        this.speed = speed;
        this.foodForSatiety = foodForSatiety;
        this.satiety = foodForSatiety * 0.5;
        this.alive = true;
    }

    /**
     * Абстрактный метод питания
     */
    public abstract void eat();

    /**
     * Перемещение животного по острову
     */
    public void move() {
        if (!alive || speed == 0 || getSatiety() < getFoodForSatiety() * 0.3) {
            return; // Не двигаемся, если сытость ниже 30%
        }

        Location newLocation = findNewLocation();
        if (newLocation != null) {
            // Проверяем, не перенаселена ли новая локация
            if (newLocation.getAnimals().size() < getMaxOnCell()) {
                // Пытаемся добавить животное в новую локацию
                if (newLocation.addAnimal(this)) {
                    location.removeAnimal(this);
                    location = newLocation;
                    logger.debug("{} перешел в локацию ({}, {})",
                            getClass().getSimpleName(),
                            newLocation.getX(),
                            newLocation.getY());
                }
            }
        }
    }
    /**
     * Перемещение животных
     */
    protected Location findNewLocation() {
        if (location == null || speed == 0) {
            return null;
        }

        Island island = location.getIsland(); // Нужно добавить поле Island в Location и сеттер
        Location[][] locations = island.getLocations();
        int currentX = location.getX();
        int currentY = location.getY();

        // Определяем возможные направления движения
        List<Location> possibleLocations = new ArrayList<>();

        // Проверяем все соседние клетки в пределах скорости
        for (int x = Math.max(0, currentX - speed); x <= Math.min(locations.length - 1, currentX + speed); x++) {
            for (int y = Math.max(0, currentY - speed); y <= Math.min(locations[0].length - 1, currentY + speed); y++) {
                // Не добавляем текущую локацию
                if (x != currentX || y != currentY) {
                    possibleLocations.add(locations[x][y]);
                }
            }
        }

        // Если есть куда двигаться - выбираем случайную локацию
        if (!possibleLocations.isEmpty()) {
            return possibleLocations.get(ThreadLocalRandom.current().nextInt(possibleLocations.size()));
        }

        return null;
    }

    /**
     * Размножение животных
     */
    public void reproduce() {
        if (isDead() || getSatiety() < getFoodForSatiety() * 0.7) return;

        Location currentLocation = getLocation();
        if (currentLocation == null) return;

        long sameSpeciesCount = currentLocation.getAnimals().stream()
                .filter(a -> a.getClass().equals(this.getClass()))
                .count();

        boolean canReproduce = sameSpeciesCount >= 2 &&
                currentLocation.getAnimals().size() < getMaxOnCell() &&
                ThreadLocalRandom.current().nextDouble() < 0.8;

        if (canReproduce) {
            try {
                AnimalSettings settings = Settings.getInstance()
                        .getAnimalSettings(this.getClass().getSimpleName());

                Animal offspring = AnimalFactory.createAnimal(this.getClass().getSimpleName(), settings);
                if (currentLocation.addAnimal(offspring)) {
                    logger.debug("{} рожден в локации ({}, {})",
                            offspring.getClass().getSimpleName(),
                            currentLocation.getX(),
                            currentLocation.getY());
                }
            } catch (Exception e) {
                logger.error("Ошибка при рождении животного", e);
            }
        }
    }

    /**
     * Проверка существования животного
     */
    public boolean isAlive() {
        return alive;
    }

    public boolean isDead() {
        return !alive;
    }

    /**
     * Смерть животного
     */
    public void die() {
        if (isDead()) return;

        Location loc = getLocation();
        boolean shouldDie = satiety <= 0 ||
                ThreadLocalRandom.current().nextDouble() < 0.05 ||
                (loc != null && loc.getAnimals().size() > getMaxOnCell() * 0.8);

        if (shouldDie) {
            alive = false;
            if (loc != null) loc.removeAnimal(this);
        }
    }

    public boolean isPredator() {
        return this instanceof Predator;
    }

    public boolean isHerbivore() {
        return this instanceof Herbivore;
    }

    /**
     * Жизненный цикл животных
     */
    @Override
    public void run() {
        if (isDead()) return;

        // Усиленное потребление энергии
        satiety -= Settings.getInstance().getAnimalEnergyConsumption() * 1.5;
        if (satiety <= 0) {
            die();
            return;
        }

        eat();

        // Двигаемся только с 70% вероятностью
        if (ThreadLocalRandom.current().nextDouble() < 0.7) {
            move();
        }

        // Размножаемся с меньшей вероятностью
        if (ThreadLocalRandom.current().nextDouble() < 0.4) {
            reproduce();
        }

        // Случайная смерть от болезней/старости
        if (ThreadLocalRandom.current().nextDouble() < 0.05) {
            die();
        }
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