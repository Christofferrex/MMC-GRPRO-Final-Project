package fungi;

import abstractObjects.Animal;
import abstractObjects.Den;
import abstractObjects.Structure;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import structures.food.Carcass;
import structures.food.Grass;

import java.awt.*;
import java.util.Random;
import java.util.Set;

/**
 * The Fungi class adds a Fungi to the World, which can inhabit Carcasses and slowly drain the Carcass' health.
 * The Fungi can spread to nearby Carcasses and whenever the Fungi's host dies, the Fungi will be placed into the
 * world.
 */
public class Fungi extends Structure implements Actor, NonBlocking, DynamicDisplayInformationProvider {
    protected Object host;
    protected Location location;
    protected int timeInWorld;
    protected boolean largeFungi;

    /**
     * Initializes a Fungi into the World with a set health and Location.
     * timeInWorld is set to 0, and the Fungi is added to the World.
     * @param location the Location of the Fungi.
     * @param health the health of the Fungi.
     * @param world the World the Fungi is in.
     */
    public Fungi(Location location, int health, World world) {
        super(health);
        this.location = location;
        timeInWorld = 0;

        world.add(this);
    }

    /**
     * Method that sets the Fungi's host to a specific Object.
     * The Fungi is set to either large or not, depending on if the host is large or not.
     * @param host the Object that the Fungi will inhabit.
     */
    public void setHost(Object host) {
        this.host = host;
        if (host instanceof Animal animalHost) largeFungi = animalHost.getLargeAnimal();
        else if (host instanceof Carcass carcass) largeFungi = carcass.getSize();
    }

    /**
     * Method that ticks up timeInWorld.
     * If the Fungi has a host and this host doesn't exist, onHostDeath() will be called.
     * If the Fungi has a host and timeInWorld is a multiple of 20, consumeHost() will be called.
     * If timeInWorld is a multiple of 20, the Fungi will take damage.
     * If the Fungi's health is equal to or less than 0, death() will be called.
     * At the end of the method, the Fungi will call spread().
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

        spread(world);
    }

    /**
     * Method that gets the health of the Fungi.
     * @return the health of the Fungi.
     */
    public int getHealth() {
        return health;
    }

    /**
     * Method that gets the Fungi's host.
     * @return the Fungi's host.
     */
    public Object getHost() {
        return host;
    }

    /**
     * Method that gets the Location of the Fungi.
     * @return the Location of the Fungi.
     */
    public Location getLocation() {
        return location;
    }

    /**
     * Method that changes the Fungi's DisplayInformation based on the size of the Fungi.
     * @return the DisplayInformation for the Fungi.
     */
    @Override
    public DisplayInformation getInformation() {
        if (largeFungi) {
            return new DisplayInformation(Color.orange, "fungi");
        }
        return new DisplayInformation(Color.orange, "fungi-small");
    }

    /**
     * Method that places Grass on the Fungi's tile whenever it dies, as long as the tile
     * is available, as well as setting host and location to null.
     * @param world the World the Fungi is in.
     */
    public void death(World world) {
        if (!(world.getNonBlocking(location) instanceof Den)) {
            Grass grass = new Grass(new Random().nextInt(Grass.getMinHealth(), Grass.getMaxHealth()), location);
            world.add(grass);
            world.setTile(location, grass);
        }
        host = null;
        location = null;
    }

    /**
     * Method that does damage to the Fungi's host and heals the Fungi.
     * @param world the World the Host and Fungi is in.
     */
    public void consumeHost(World world) {
        if (host instanceof Animal animalHost) {
            animalHost.takeDamage(1);
            health++;
        }
        else if (host instanceof Structure structureHost) {
            structureHost.damageStructure(1, world);
            health++;
        }
    }

    /**
     * Method that gets a set of Locations around the Fungi in a radius of 3 tiles and checks
     * if there is a Carcass within the set that doesn't already have Fungi,
     * in which the Fungi will then spread to this Carcass and create a new Fungi in it, as well
     * as set this Carcass as the new Fungi's host.
     * @param world the World the Fungi is in.
     */
    public void spread(World world) {
        Set<Location> neighbours = world.getSurroundingTiles(location, 3);
        for (Location neighbour : neighbours) {
            Object neighbouringObject = world.getTile(neighbour);
            if (neighbouringObject == null) continue;
            if (neighbouringObject instanceof Carcass carcass && !carcass.hasFungi()) {
                Fungi newFungi = new Fungi(world.getLocation(carcass), 4, world);
                carcass.setFungi(newFungi);
                newFungi.setHost(carcass);
            }
        }
    }

    /**
     * Method that sets host to null and places a Fungi in the World, as long as the tile
     * the host was on is available.
     * @param world the World the Host and Fungi is in.
     */
    public void onHostDeath(World world) {
        host = null;
        Object potentialObstacle = world.getNonBlocking(location);
        if (potentialObstacle instanceof Den) return;
        else if (potentialObstacle != null) world.delete(potentialObstacle);
        world.setTile(location, this);
    }
}
