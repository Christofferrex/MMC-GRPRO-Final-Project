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

public class Carcass extends Structure implements Actor, DynamicDisplayInformationProvider {
    private final boolean isLarge;
    private int timeInWorld = 0;
    private int allowedTimeInWorld = 20;
    private Random r;
    private Fungi fungi;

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

    public boolean getSize() {
        return isLarge;
    }

    public int getHealth() {
        return health;
    }

    @Override
    public DisplayInformation getInformation() {
        if (isLarge) {
            return new DisplayInformation(Color.red, "carcass");
        }
        return new DisplayInformation(Color.red, "carcass-small");
    }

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

    public void decompose(World world) {
        health = 0;
        world.delete(this);
    }

    public void setFungi(Fungi newFungi) {
        fungi = newFungi;
    }

    public boolean hasFungi() {
        return fungi != null;
    }
}
