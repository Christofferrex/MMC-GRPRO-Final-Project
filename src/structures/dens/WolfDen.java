package structures.dens;

import abstractObjects.Animal;
import abstractObjects.Den;
import animals.Rabbit;
import animals.Wolf;
import itumulator.world.Location;

import java.util.ArrayList;
import java.util.List;

/**
 * An extension of the {@link Den} class, representing a den for {@link Wolf} objects. It's almost identical to the {@link Den} class, except it overrides {@link Den#reproductionAvailable()} as the wolves reproduction behaviour is a bit different.
 */
public class WolfDen extends Den {

    /**
     * Instantiates a new {@link WolfDen} object.
     * @param health The amount of health the {@link WolfDen} object should have. The object is destroyed if the value reaches 0.
     * @param capacity The amount of {@link Wolf} objects that can live in the {@link WolfDen}.
     * @param location The {@link Location} of the {@link WolfDen} object.
     */
    public WolfDen(int health, int capacity, Location location) {
        super(health, capacity, location);
    }

    /**
     * Returns whether reproduction is available in the {@link WolfDen} or not and marks 2 {@link Wolf} objects as having reproduced if true. {@link Wolf} objects cannot reproduce if the den is at full capacity unlike {@link Rabbit} objects.
     * @return true if reproduction is available, otherwise false.
     */
    @Override
    public boolean reproductionAvailable() {
        if (animalAmount() < 2 || atFullCapacity()) return false;
        int animalsReady = 0;
        List<Animal> readyAnimals = new ArrayList<>();
        for (Animal animal : currentAnimals) {
            if (animal != null && !animal.getReproducedTonight() && animal.getAge() >= 2) {
                animalsReady++;
                readyAnimals.add(animal);
            }
        }
        if (animalsReady >= 2) {
            readyAnimals.get(0).setReproducedTonight(true);
            readyAnimals.get(1).setReproducedTonight(true);
            return true;
        }
        return false;
    }
}
