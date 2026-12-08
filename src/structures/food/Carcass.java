package structures.food;

import abstractObjects.Structure;
import enums.FoodType;
import fungi.Fungi;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;

import java.awt.*;
import java.util.Random;

/**
 * The Carcass class adds a Carcass to the world, which can be eaten by Animals who eat meat.
 * After a certain amount of time, the Carcass will decompose, removing it from the world.
 * Carcass uses an Object of the type Random which determines if the Carcass has Fungi.
 */
public class Carcass extends Structure implements Actor, DynamicDisplayInformationProvider {
    private final boolean isLarge;
    private int timeInWorld = 0;
    private int allowedTimeInWorld = 20;
    private Random r;
    private Fungi fungi;

    /**
     * initializes a Carcass with an amount of health. The Carcass can be large or not and
     * the Carcass can contain a fungus or not. The Carcass sets a new Random, which will
     * determine if the Carcass grows a fungus or not.
     * Carcass' foodType is set to meat.
     * Carcass changes the allowedTimeInWorld if the Carcass is large
     * @param health of the carcass.
     * @param isLarge size of the carcass.
     * @param fungi on the carcass.
     */
    public Carcass(int health, boolean isLarge, Fungi fungi) {
        super(health);
        this.isLarge = isLarge;
        this.fungi = fungi;
        r = new Random();
        foodType = FoodType.meat;
        if (isLarge) {
            allowedTimeInWorld = 40;
        }
    }

    /**
     * method that gets the boolean value of isLarge, meaning if the Carcass is large or not.
     * @return isLarge the size of the Carcass.
     */
    public boolean getSize() {
        return isLarge;
    }

    /**
     * method that gets the health of the Carcass.
     * @return health of the Carcass.
     */
    public int getHealth() {
        return health;
    }

    /**
     * Method that sets the DisplayInformation of the Carcass based on if it is large or not.
     * @return DisplayInformation of the Carcass.
     */
    @Override
    public DisplayInformation getInformation() {
        if (isLarge) {
            return new DisplayInformation(Color.red, "carcass");
        }
        return new DisplayInformation(Color.red, "carcass-small");
    }

    /**
     * method that ticks up the Carcass' timeInWorld and checks if it has spent too long in the World,
     * if true it will then call the decompose() method.
     * also checks if the Random is equal to or below a certain threshold, that being 5%, in which it will then
     * grow a new fungus and become this fungus' host.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        timeInWorld++;
        if (timeInWorld >= allowedTimeInWorld) {
            this.decompose(world);
        }
        if (fungi == null && r.nextDouble() <= 0.05) {
            setFungi(new Fungi(world.getLocation(this), 4, world));
            fungi.setHost(this);
        }
    }

    /**
     * method that sets the Carcass' health to 0 and removes it from the world.
     * @param world to remove the Carcass from the World.
     */
    public void decompose(World world) {
        health = 0;
        world.delete(this);
    }

    /**
     * method that sets the Carcass' Fungi to a newly grown fungus.
     * @param newFungi the fungus that grows on the Carcass
     */
    public void setFungi(Fungi newFungi) {
        fungi = newFungi;
    }

    /**
     * method that gets the boolean value for the Carcass' Fungi status.
     * @return true if the Carcass has Fungi
     */
    public boolean hasFungi() {
        return fungi != null;
    }
}
