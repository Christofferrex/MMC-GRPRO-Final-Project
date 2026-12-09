package structures.food;

import abstractObjects.Structure;
import enums.FoodType;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;
import itumulator.world.World;

import java.awt.*;
import java.util.Random;

/**
 * The BerryBush class adds a BerryBush to the world, which can grow berries that Bears can eat from.
 * BerryBush uses an Object of the type Random, which creates a random double to determine if the bush will grow berries.
 */
public class BerryBush extends Structure implements Actor, DynamicDisplayInformationProvider {
    private boolean berriesAvailable;
    private final Random r;

    /**
     * Initializes a BerryBush with a set health. The BerryBush's foodType is set to plant,
     * it doesn't have berries on it at the start and also sets a new Random that will be used
     * to grow berries.
     * @param health of the BerryBush.
     */
    public BerryBush(int health) {
        super(health);
        foodType = FoodType.plant;
        berriesAvailable = false;
        r = new Random();
    }


    /**
     * Method that gets the health of the BerryBush.
     * @return health of the BerryBush.
     */
    public int getHealth() {
        return health;
    }

    /**
     * Method that helps set the DisplayInformation of the BerryBush dependent on if
     * the BerryBush has berries or not.
     * @return DisplayInformation of the BerryBush.
     */
    @Override
    public DisplayInformation getInformation() {
        if (berriesAvailable) {
            return new DisplayInformation(Color.blue, "bush-berries");
        }
        return new DisplayInformation(Color.green, "bush");
    }

    /**
     * Method that checks if the BerryBush's random is equal to or below a certain threshold, being 1%, in which it will then
     * call makeBerriesAvailable(), which grows berries in the bush.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        if (r.nextDouble() > 0.01) return;
        makeBerriesAvailable();
    }

    /**
     * Method that sets berriesAvailable to true.
     */
    public void makeBerriesAvailable() {
        berriesAvailable = true;
    }

    /**
     * Method that sets berriesAvailable to false.
     */
    public void resetBerriesAvailable() {
        berriesAvailable = false;
    }

    /**
     * Method that checks if the bush contains berries.
     * @return berriesAvailable
     */
    public boolean isBerriesAvailable(){
        return berriesAvailable;
    }
}
