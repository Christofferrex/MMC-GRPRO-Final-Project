package fungi;

import abstractObjects.Animal;
import itumulator.world.Location;
import itumulator.world.World;

import java.util.Set;

public class Cordyceps extends Fungi {

    public Cordyceps(Location location, int health, World world) {
        super(location, health, world);
        timeInWorld = 0;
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

        if (timeInWorld % 10 == 0) {
            spread(world);
        }
    }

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
