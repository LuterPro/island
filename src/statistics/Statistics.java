package statistics;

import models.animals.Animal;
import models.island.Island;
import models.island.Location;

import java.util.HashMap;
import java.util.Map;

/**
 * Сбор статистики
 */
public record Statistics(Island island) {

    /**
     * Вывод статистики
     */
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

        System.out.println("\n=== Статистика ===");
        System.out.println("Всего животных: " + totalAnimals);
        System.out.println("Всего растений: " + totalPlants);

        System.out.println("\nЖивотные по типу:");
        animalsByType.forEach((type, count) ->
                System.out.println(type + ": " + count));
    }

    /**
     * Условия остановки симуляции
     */
    public boolean shouldStopSimulation() {
        Map<String, Integer> animalsByType = getAnimalsByType();

        // 1. Все животные умерли
        if (animalsByType.isEmpty()) {
            System.out.println("Финал: все животные погибли");
            return true;
        }

        // 2. Остались только хищники
        if (onlyPredatorsLeft(animalsByType) &&
                animalsByType.values().stream().mapToInt(i->i).sum() > 1) {
            System.out.println("Финал: остались только хищники");
            return true;
        }

        // 3. Остались только травоядные
        if (onlyHerbivoresLeft(animalsByType) &&
                animalsByType.values().stream().mapToInt(i->i).sum() > 1) {
            System.out.println("Финал: остались только травоядные");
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
