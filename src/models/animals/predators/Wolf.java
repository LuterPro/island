package models.animals.predators;

import models.animals.Animal;
import models.animals.herbivore.Rabbit;
import models.animals.omnivore.Duck;
import settings.AnimalSettings;

public class Wolf extends Predator {
    public Wolf(AnimalSettings settings) {
        super(settings.weight(),
                settings.maxOnCell(),
                settings.speed(),
                settings.foodForSatiety());
    }

    @Override
    protected double getPreyProbability(Class<? extends Animal> preyClass) {
        if (preyClass.equals(Rabbit.class)) return 0.6;
        if (preyClass.equals(Duck.class)) return 0.5;
        return 0;
    }
}
