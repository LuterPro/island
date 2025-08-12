package models.animals.omnivore;

import models.animals.Animal;
import models.animals.herbivore.Caterpillar;
import models.island.Location;
import models.plants.Plant;
import settings.AnimalSettings;
import settings.Settings;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Duck extends Animal {
    public Duck(AnimalSettings settings) {
        super(settings.weight(),
                settings.maxOnCell(),
                settings.speed(),
                settings.foodForSatiety());
    }

    @Override
    public void eat() {
        if (!isAlive()) return;

        Location currentLocation = getLocation();
        if (currentLocation == null) return;

        // Пытаемся съесть гусеницу (с вероятностью из настроек)
        if (tryEatCaterpillar(currentLocation)) {
            return;
        }
        // Если гусениц нет или не получилось съесть, едим растения
        tryEatPlant(currentLocation);
    }

    private boolean tryEatCaterpillar(Location location) {
        List<Caterpillar> caterpillars = location.getAnimals().stream()
                .filter(a -> a instanceof Caterpillar)
                .map(a -> (Caterpillar) a)
                .toList();

        if (!caterpillars.isEmpty()) {
            Caterpillar caterpillar = caterpillars.get(
                    ThreadLocalRandom.current().nextInt(caterpillars.size()));

            double probability = Settings.getInstance()
                    .getEatingProbability("Duck", "Caterpillar");

            if (ThreadLocalRandom.current().nextDouble() < probability) {
                double eaten = Math.min(caterpillar.getWeight(),
                        getFoodForSatiety() - getSatiety());
                setSatiety(getSatiety() + eaten);
                caterpillar.die();
                return true;
            }
        }
        return false;
    }

    private void tryEatPlant(Location location) {
        List<Plant> plants = location.getPlants();

        if (!plants.isEmpty()) {
            Plant plant = plants.get(
                    ThreadLocalRandom.current().nextInt(plants.size()));

            double probability = Settings.getInstance()
                    .getEatingProbability("Duck", "Plant");

            if (ThreadLocalRandom.current().nextDouble() < probability) {
                double eaten = Math.min(plant.getWeight(),
                        getFoodForSatiety() - getSatiety());
                plant.setWeight(plant.getWeight() - eaten);
                setSatiety(getSatiety() + eaten);

                if (plant.getWeight() <= 0) {
                    location.removePlant(plant);
                }
            }
        }
    }
}
