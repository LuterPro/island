package models.animals.herbivore;

import models.animals.Animal;
import settings.AnimalSettings;

public class Caterpillar extends Animal {
    public Caterpillar(AnimalSettings settings) {
        super(settings.weight(),
                settings.maxOnCell(),
                settings.speed(),
                settings.foodForSatiety());
    }

    @Override
    public void eat() {
    }
}
