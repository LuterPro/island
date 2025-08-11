package models.animals.herbivore;

import settings.AnimalSettings;

public class Rabbit extends Herbivore {
    public Rabbit(AnimalSettings settings) {
        super(settings.weight(),
                settings.maxOnCell(),
                settings.speed(),
                settings.foodForSatiety());
    }
}
