package statistics;

import models.animals.Animal;
import models.island.Island;
import models.island.Location;

import java.util.HashMap;
import java.util.Map;

public class Statistics {
    private final Island island;

    public Statistics(Island island) {
        this.island = island;
    }

    public void printStatistics() {
        int totalAnimals = 0;
        int totalPlants = 0;
        Map<String, Integer> animalsByType = new HashMap<>();

        for (Location[] row : island.getLocations()) {
            for (Location location : row) {
                totalPlants += location.getPlants().size();

                for (Animal animal : location.getAnimals()) {
                    totalAnimals++;
                    String animalType = animal.getClass().getSimpleName();
                    animalsByType.merge(animalType, 1, Integer::sum);
                }
            }
        }

        System.out.println("\n=== Island Statistics ===");
        System.out.println("Total animals: " + totalAnimals);
        System.out.println("Total plants: " + totalPlants);

        System.out.println("\nAnimals by type:");
        animalsByType.forEach((type, count) ->
                System.out.println(type + ": " + count));
    }

    public boolean shouldStopSimulation() {
        Map<String, Integer> animalsByType = getAnimalsByType();

        // 1. Все животные умерли
        if (animalsByType.isEmpty()) {
            System.out.println("Simulation stopped: All animals died");
            return true;
        }

        // 2. Остались только хищники
        if (onlyPredatorsLeft(animalsByType)) {
            System.out.println("Simulation stopped: Only predators left");
            return true;
        }

        // 3. Остались только травоядные
        if (onlyHerbivoresLeft(animalsByType)) {
            System.out.println("Simulation stopped: Only herbivores left");
            return true;
        }

        return false;
    }

    private boolean onlyPredatorsLeft(Map<String, Integer> animalsByType) {
        for (Location[] row : island.getLocations()) {
            for (Location location : row) {
                for (Animal animal : location.getAnimals()) {
                    if (!animal.isPredator()) {
                        return false;
                    }
                }
            }
        }
        return !animalsByType.isEmpty();
    }

    private boolean onlyHerbivoresLeft(Map<String, Integer> animalsByType) {
        for (Location[] row : island.getLocations()) {
            for (Location location : row) {
                for (Animal animal : location.getAnimals()) {
                    if (!animal.isHerbivore()) {
                        return false;
                    }
                }
            }
        }
        return !animalsByType.isEmpty();
    }

    private Map<String, Integer> getAnimalsByType() {
        Map<String, Integer> animalsByType = new HashMap<>();

        for (Location[] row : island.getLocations()) {
            for (Location location : row) {
                for (Animal animal : location.getAnimals()) {
                    String animalType = animal.getClass().getSimpleName();
                    animalsByType.merge(animalType, 1, Integer::sum);
                }
            }
        }

        return animalsByType;
    }
}
