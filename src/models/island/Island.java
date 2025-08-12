package models.island;

import models.factorys.AnimalFactory;
import models.plants.Plant;
import statistics.Statistics;

import java.util.concurrent.*;

import static models.animals.Animal.logger;

/**
 * Класс для создания острова
 */
public class Island {
    private final Location[][] locations;
    private final ScheduledExecutorService executor;
    private final Statistics statistics;

    /**
     * Конструктор
     * width - ширина острова
     * height - высота острова
     */
    public Island(int width, int height) {
        locations = new Location[width][height];
        executor = Executors.newScheduledThreadPool(4);
        statistics = new Statistics(this);

        initializeLocations();
        initializeEntities();
    }

    /**
     * Инициализация локаций острова
     */
    private void initializeLocations() {
        for (int x = 0; x < locations.length; x++) {
            for (int y = 0; y < locations[x].length; y++) {
                locations[x][y] = new Location(this, x, y);
            }
        }
    }

    /**
     * Инициализация животных и растений на острове
     */
    private void initializeEntities() {
        try {
            AnimalFactory.initializeAnimals(this);
        } catch (Exception e) {
            logger.error("Ошибка добавления животного", e);
        }
        for (Location[] row : locations) {
            for (Location location : row) {
                if (ThreadLocalRandom.current().nextDouble() < 0.7) {
                    location.addPlant(new Plant(1.0));
                }
            }
        }
    }

    public Location[][] getLocations() {
        return locations;
    }

    /**
     * Запуск симуляции
     */
    public void startSimulation() {
        executor.scheduleAtFixedRate(() -> {
            statistics.printStatistics();
            if (statistics.shouldStopSimulation()) {
                stopSimulation();
            }
        }, 0, 5, TimeUnit.SECONDS);

        executor.scheduleAtFixedRate(this::plantGrowthTask, 0, 1, TimeUnit.SECONDS);
        executor.scheduleAtFixedRate(this::animalLifeCycleTask, 0, 1, TimeUnit.SECONDS);
    }

    /**
     * Остановка симуляции
     */
    public void stopSimulation() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        System.exit(0);
    }
    /**
     * Рост растений
     */
    private void plantGrowthTask() {
        for (Location[] row : locations) {
            for (Location location : row) {
                location.getPlants().forEach(Plant::grow); // Рост существующих растений
                if (ThreadLocalRandom.current().nextDouble() < 0.3) { // 30% вероятность
                    location.addPlant(new Plant(1.0)); // Создание нового растения
                }
            }
        }
    }

    /**
     * Задача жизненного цикла животных
     */
    private void animalLifeCycleTask() {
        for (Location[] row : locations) {
            for (Location location : row) {
                location.getAnimals().forEach(executor::execute);
            }
        }
    }
}