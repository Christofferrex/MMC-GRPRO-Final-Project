package structures.food;

import abstractObjects.Structure;
import enums.FoodType;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;

import java.util.*;

public class Grass extends Structure implements Actor, NonBlocking {
    private final static int minHealth = 2, maxHealth = 3;
    private final Random r;
    private final Location location;

    public Grass(int health, Location location) {
        super(health);
        r = new Random();
        this.location = location;
        foodType = FoodType.plant;
    }

    public static int getMinHealth() { return minHealth; }

    public static int getMaxHealth() { return maxHealth; }

    @Override
    public void act(World world) {
        if (r.nextDouble() > 0.025) return;
        growGrass(world);
    }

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