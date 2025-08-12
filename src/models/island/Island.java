package models.island;

import models.animals.herbivore.Rabbit;
import models.animals.predators.Wolf;
import models.plants.Plant;
import settings.AnimalSettings;
import settings.Settings;
import statistics.Statistics;

import java.util.concurrent.*;

public class Island {
    private final Location[][] locations;
    private final ScheduledExecutorService executor;
    private final Statistics statistics;

    public Island(int width, int height) {
        locations = new Location[width][height];
        executor = Executors.newScheduledThreadPool(4);
        statistics = new Statistics(this);

        initializeLocations();
        initializeEntities();
    }

    private void initializeLocations() {
        for (int x = 0; x < locations.length; x++) {
            for (int y = 0; y < locations[x].length; y++) {
                locations[x][y] = new Location(x, y);
            }
        }
    }

    private void initializeEntities() {
        Settings settings = Settings.getInstance();
        // Пример инициализации кроликов
        AnimalSettings rabbitSettings = settings.getAnimalSettings("Rabbit");
        for (int i = 0; i < 50; i++) {
            Rabbit rabbit = new Rabbit(rabbitSettings);
            Location randomLoc = locations[ThreadLocalRandom.current().nextInt(locations.length)]
                    [ThreadLocalRandom.current().nextInt(locations[0].length)];
            randomLoc.addAnimal(rabbit);
        }

        // Пример инициализации волков
        AnimalSettings wolfSettings = settings.getAnimalSettings("Wolf");
        for (int i = 0; i < 10; i++) {
            Wolf wolf = new Wolf(wolfSettings);
            Location randomLoc = locations[ThreadLocalRandom.current().nextInt(locations.length)]
                    [ThreadLocalRandom.current().nextInt(locations[0].length)];
            randomLoc.addAnimal(wolf);
        }
    }

    public Location[][] getLocations() {
        return locations;
    }

    public void startSimulation() {
        ScheduledFuture<?> statsFuture = executor.scheduleAtFixedRate(() -> {
            statistics.printStatistics();
            if (statistics.shouldStopSimulation()) {
                stopSimulation();
            }
        }, 0, 5, TimeUnit.SECONDS);

        executor.scheduleAtFixedRate(this::plantGrowthTask, 0, 1, TimeUnit.SECONDS);
        executor.scheduleAtFixedRate(this::animalLifeCycleTask, 0, 1, TimeUnit.SECONDS);
    }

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

    private void plantGrowthTask() {
        for (Location[] row : locations) {
            for (Location location : row) {
                location.getPlants().forEach(Plant::grow); // Рост существующих растений
                // Добавление новых растений (можно добавить здесь)
                if (ThreadLocalRandom.current().nextDouble() < 0.3) { // 30% вероятность
                    location.addPlant(new Plant(1.0)); // Создание нового растения
                }
            }
        }
    }

    private void animalLifeCycleTask() {
        for (Location[] row : locations) {
            for (Location location : row) {
                location.getAnimals().forEach(executor::execute);
            }
        }
    }
}