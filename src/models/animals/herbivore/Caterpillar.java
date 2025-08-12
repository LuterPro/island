package models.animals.herbivore;

import models.animals.Animal;
import models.island.Location;
import models.plants.Plant;
import settings.AnimalSettings;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Caterpillar extends Animal {
    public Caterpillar(AnimalSettings settings) {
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

        List<Plant> plants = currentLocation.getPlants();
        if (!plants.isEmpty()) {
            Plant plant = plants.get(ThreadLocalRandom.current().nextInt(plants.size()));
            double eaten = Math.min(plant.getWeight(), getFoodForSatiety() - getSatiety());

            plant.setWeight(plant.getWeight() - eaten);
            setSatiety(getSatiety() + eaten);

            if (plant.getWeight() <= 0) {
                currentLocation.removePlant(plant);
            }
        }
    }
}
