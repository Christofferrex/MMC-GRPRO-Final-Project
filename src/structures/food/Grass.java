package structures.food;

import abstractObjects.Structure;
import animals.Rabbit;
import enums.FoodType;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.*;

/**
 *Grass is an extension of the {@link Structure} class which implements the {@link Actor} and {@link NonBlocking} interfaces. Its purpose is to serve as a food source for {@link Rabbit} objects. Grass is capable of spreading to nearby tiles if they don't already have a {@link NonBlocking} object. The {@link Grass} class has static fields for the intended minimum and maximum health of {@link Grass} objects. The varying amounts of health exist to simulate different densities of grass.
 */
public class Grass extends Structure implements Actor, NonBlocking {
    private final static int minHealth = 2, maxHealth = 3;
    private final Random r;
    private final Location location;

    /**
     * Constructor for instantiating a new {@link Grass} object.
     * @param health The health of the {@link Grass} object. When the health reaches a value of 0 or lower, it's destroyed.
     * @param location The {@link Location} of the {@link Grass} object.
     */
    public Grass(int health, Location location) {
        super(health);
        r = new Random();
        this.location = location;
        foodType = FoodType.plant;
    }

    /**
     * Returns the intended minimum health threshold for a {@link Grass} object.
     * @return The minHealth field of the {@link Grass} class.
     */
    public static int getMinHealth() {
        return minHealth;
    }

    /**
     * Returns the intended maximum health threshold for a {@link Grass} object.
     * @return The maxHealth field of the {@link Grass} class.
     */
    public static int getMaxHealth() {
        return maxHealth;
    }

    /**
     * Uses an object of the {@link Random} class to determine whether the grass should spread to a nearby tile.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        if (r.nextDouble() > 0.025) return;
        growGrass(world);
    }

    /**
     * Finds all available nearby tiles that grass can be spread to and picks a random one to create a new {@link Grass} object on if there are any available.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void growGrass(World world) {
        List<Location> surroundingTiles = new ArrayList<>(world.getSurroundingTiles(location));
        List<Location> validLocations = new ArrayList<>();
        for (Location surroundingLocation : surroundingTiles) {
            if (!world.containsNonBlocking(surroundingLocation)) {
                validLocations.add(surroundingLocation);
            }
        }
        if (validLocations.isEmpty()) return;

        Location grassLocation = validLocations.get(r.nextInt(0, validLocations.size()));
        Grass grass = new Grass(r.nextInt(minHealth, maxHealth), grassLocation);
        world.setTile(grassLocation, grass);
    }
}