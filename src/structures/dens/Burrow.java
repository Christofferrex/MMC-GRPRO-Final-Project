package structures.dens;

import abstractObjects.Den;
import itumulator.world.Location;

public class Burrow extends Den {
    /**
     * constructor for the Burrow class, where it instantiates and initiates the class' and the super class' fields.
     * @param health: used to designate how much damage this specific structure can take before it is destroyed.
     * @param capacity: used as a cap on how many animals can be inside the Den.
     * @param location: used to designate where in the world it will be placed, and will also be used for pathfinding purposes.
     */
    public Burrow(int health, int capacity,  Location location) {
        super(health, capacity, location);
    }
}