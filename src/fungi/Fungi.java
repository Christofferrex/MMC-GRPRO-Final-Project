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

public class Fungi extends Structure implements Actor, NonBlocking, DynamicDisplayInformationProvider {
    protected Object host;
    protected Location location;
    protected int timeInWorld;
    protected boolean largeFungi;

    public Fungi(Location location, int health, World world) {
        super(health);
        this.location = location;
        timeInWorld = 0;

        world.add(this);
    }

    public void setHost(Object host) {
        this.host = host;
        if (host instanceof Animal animalHost) largeFungi = animalHost.getLargeAnimal();
        else if (host instanceof Carcass carcass) largeFungi = carcass.getSize();
    }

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

    public int getHealth() {
        return health;
    }

    public Object getHost() {
        return host;
    }

    public Location getLocation() {
        return location;
    }

    @Override
    public DisplayInformation getInformation() {
        if (largeFungi) {
            return new DisplayInformation(Color.orange, "fungi");
        }
        return new DisplayInformation(Color.orange, "fungi-small");
    }

    public void death(World world) {
        if (!(world.getNonBlocking(location) instanceof Den)) {
            Grass grass = new Grass(new Random().nextInt(Grass.getMinHealth(), Grass.getMaxHealth()), location);
            world.add(grass);
            world.setTile(location, grass);
        }
        host = null;
        location = null;
    }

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

    public void onHostDeath(World world) {
        host = null;
        Object potentialObstacle = world.getNonBlocking(location);
        if (potentialObstacle instanceof Den) return;
        else if (potentialObstacle != null) world.delete(potentialObstacle);
        world.setTile(location, this);
    }
}
