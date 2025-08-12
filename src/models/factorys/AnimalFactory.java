package models.factorys;

import models.animals.Animal;
import models.animals.herbivore.Caterpillar;
import models.animals.herbivore.Rabbit;
import models.animals.omnivore.Duck;
import models.animals.predators.Wolf;
import models.island.Island;
import models.island.Location;
import settings.AnimalSettings;
import settings.Settings;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static models.animals.Animal.logger;

public class AnimalFactory {
    public static void initializeAnimals(Island island) {
        Settings settings = Settings.getInstance();
        Location[][] locations = island.getLocations();

        if (settings.getAllAnimalSettings().isEmpty()) {
            logger.error("Не найдена конфигурация животных");
        }
        for (Map.Entry<String, AnimalSettings> entry :
                settings.getAllAnimalSettings().entrySet()) {

            String animalType = entry.getKey();
            AnimalSettings animalSettings = entry.getValue();

            for (int i = 0; i < animalSettings.initialCount(); i++) {
                Animal animal = createAnimal(animalType, animalSettings);
                Location randomLoc = getRandomLocation(locations);
                randomLoc.addAnimal(animal);
            }
        }
    }

    public static Animal createAnimal(String type, AnimalSettings settings) {
        return switch (type) {
            case "Wolf" -> new Wolf(settings);
            case "Rabbit" -> new Rabbit(settings);
            case "Duck" -> new Duck(settings);
            case "Caterpillar" -> new Caterpillar(settings);
            default -> throw new IllegalArgumentException("Unknown type: " + type);
        };
    }

    private static Location getRandomLocation(Location[][] locations) {
        return locations[ThreadLocalRandom.current().nextInt(locations.length)]
                [ThreadLocalRandom.current().nextInt(locations[0].length)];
    }
}