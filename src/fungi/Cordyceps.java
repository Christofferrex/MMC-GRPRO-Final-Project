package fungi;

import abstractObjects.Animal;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.Set;

/**
 * The Cordyceps class adds a Cordyceps to the World, which can inhabit Animals and drains the
 * inhabited Animal's health. The Cordyceps can spread to other Animals on a new night, whenever an
 * Animal is directly next to the Cordyceps' host.
 */
public class Cordyceps extends Fungi {

    /**
     * Initializes a Cordyceps into the World with a set Location and health.
     * timeInWorld is set to 0.
     * @param location the Location of the Cordyceps.
     * @param health the health of the Cordyceps.
     * @param world the world the Cordyceps is in.
     */
    public Cordyceps(Location location, int health, World world) {
        super(location, health, world);
        timeInWorld = 0;
    }

    /**
     * Method that overrides the Cordyceps' act method and ticks up timeInWorld.
     * If the Cordyceps has a host and this host doesn't exist, onHostDeath() will be called.
     * If the Cordyceps has a host and timeInWorld is a multiple of 20, consumeHost() will be called.
     * If timeInWorld is a multiple of 20, the Cordyceps will take damage.
     * If the Cordyceps' health is equal to or less than 0, death() will be called.
     * Unlike the Fungi, the Cordyceps only calls spread whenever timeInWorld is a multiple of 10, meaning
     * whenever it turns night.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        timeInWorld++;

        if (host != null && !world.contains(host)) onHostDeath(world);
        else if (host != null && timeInWorld % 20 == 0) consumeHost(world);
        else if (timeInWorld % 20 == 0) damageStructure(1, world);

        if (health <= 0) {
            death(world);
            return;
        }

        if (timeInWorld % 10 == 0) {
            spread(world);
        }
    }

    /**
     * Method that overrides the Fungi's spread method.
     * This method gets a set of locations around the Cordyceps in a radius of 1.
     * If the set contains an Animal that doesn't already have Cordyceps, the Cordyceps
     * will spread to this Animal, creating a new Cordyceps and setting this
     * Animal as the new Cordyceps' host.
     * @param world the World the Cordyceps is in.
     */
    @Override
    public void spread(World world) {
        Set<Location> neighbours = world.getSurroundingTiles(location, 1);
        for (Location neighbour : neighbours) {
            Object neighbouringObject = world.getTile(neighbour);
            if (neighbouringObject == null) continue;
            if (neighbouringObject instanceof Animal animal && !animal.hasCordyceps()) {
                Cordyceps newCordyceps = new Cordyceps(world.getLocation(animal), 4, world);
                animal.setCordyceps(newCordyceps);
                newCordyceps.setHost(animal);
            }
        }
    }
}
