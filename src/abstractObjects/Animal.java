package abstractObjects;

import enums.FoodType;
import fungi.Cordyceps;
import itumulator.simulator.*;
import itumulator.world.*;
import structures.food.Carcass;

import java.util.*;

/**
 * The Animal class is an abstract class, and the super class of Bear, Rabbit and Wolf. Animal has the basis for
 * each Animals reproduction, eating, taking damage, random movement, movement in a certain direction,
 * what happens on a new day or a new night, the Cordyceps and what happens when an Animal dies.
 */
public abstract class Animal implements Actor {
    protected int energy;
    protected int health;
    protected int age;
    protected int timeInWorld;
    protected boolean hasEaten = false;
    protected boolean largeAnimal;
    protected List<FoodType> foodType;
    protected final Random r;

    protected boolean dead = false;
    protected boolean reproducedTonight = false;

    protected Cordyceps cordyceps;

    /**
     * Initializes an Animal in the World with a set energy, health, age and Cordyceps.
     * Also sets timeInWorld to 0, creates a new ArrayList of foodTypes and a new Random which
     * will be used for Random movement.
     * @param energy the Animal's energy.
     * @param health the Animal's health.
     * @param age the Animal's age (starts at 0).
     * @param cordyceps the Animal's Cordyceps.
     */
    //constructor
    public Animal(int energy, int health, int age, Cordyceps cordyceps) {
        this.energy = energy;
        this.health = health;
        this.age = age;
        timeInWorld = 0;
        foodType = new ArrayList<>();
        r = new Random();
        this.cordyceps = cordyceps;
    }

    /**
     * Abstract method used in Animal's subclasses for creating new Animals.
     * @return a newly created Animal Object.
     */
    //abstract method for breeding
    public abstract Object createOffspring();

    /**
     * Method that runs whenever the Animal dies. Sets dead to true and removes the Animal from the World.
     * Also spawns a new Carcass if the Location the Animal died at is empty.
     * The Carcass' health and size is based on if the Animal is large or not, Fungi is set to null.
     * @param world the World the Animal is in.
     */
    public void onAnimalDeath(World world) {
        dead = true;

        Location animalLocation = getLocation(world);
        world.delete(this);

        if (world.isTileEmpty(animalLocation)) {
            Carcass carcass = new Carcass(largeAnimal ? 5 : 3, largeAnimal, null);
            world.add(carcass);
            world.setTile(animalLocation, carcass);
        }
    }

    /**
     * Method that runs on the tick where it turns to day.
     * If the Animal hasn't eaten, it will call starve(), to deal damage to the Animal.
     * Animal also calls ageUp() to increase age and resetHasEaten() to set hasEaten to false,
     * so the Animal can eat again.
     * @param world the World the Rabbit is in.
     */
    public void newDay(World world) {
        if (!this.hasEaten) {
            this.starve();
        }
        this.ageUp();
        this.resetHasEaten();
    }

    /**
     * Method that runs on the tick where it turns to night.
     * Sets reproducedTonight to false, so the Animal can reproduce again.
     * @param world the World the Animal is in.
     */
    public void newNight(World world) {
        reproducedTonight = false;
    }

    /**
     * Method that gets the health of the Animal.
     * @return the Animal's health.
     */
    public int getHealth() { return health; }

    /**
     * Method that gets the energy of the Animal.
     * @return the Animal's energy.
     */
    public int getEnergy() { return energy; }

    /**
     * Method that gets the energy of the Animal.
     * @return the Animal's energy.
     */
    public int getAge() { return age; }

    /**
     * Method that gets the size of the Animal, which is large or not.
     * @return the Animal's size.
     */
    public boolean getLargeAnimal() { return largeAnimal; }

    /**
     * Method that returns true if the Animal has eaten today.
     * @return hasEaten.
     */
    public boolean getHasEaten() { return hasEaten; }

    /**
     * Method that returns the Location of the Animal.
     * @param world the World the Animal is in.
     * @return the Location of the Animal.
     */
    public abstract Location getLocation(World world);

    /**
     * Method that increases the age of the Animal as well as calling energyDown() if
     * the Animal's age is a multiple of 2.
     */
    //adds age
    public void ageUp() {
        age++;
        if (this.age % 2 == 0) {
            this.energyDown();
        }
    }

    /**
     * Method that decreases the energy of the Animal.
     */
    //removes energy
    public void energyDown() {
        energy--;
    }

    /**
     * Method that sets hasEaten to true and increases the health of the Animal.
     */
    //sets hasEaten to true and increases health
    public void eat() {
        hasEaten = true;
        health++;
    }

    /**
     * Method that decreases the health of the Animal.
     */
    //removes health
    public void starve() {
        health--;
    }

    /**
     * Method that sets hasEaten to false, so the Animal can eat again.
     */
    //sets hasEaten to false
    public void resetHasEaten() {
        hasEaten = false;
    }

    /**
     * Method that returns true if the Animal has a Cordyceps.
     * @return true if the Animal has a Cordyceps.
     */
    public boolean hasCordyceps() {
        return cordyceps != null;
    }

    /**
     * Sets the Animal's Cordyceps to a new Cordyceps that will inhabit it.
     * @param newCordyceps the Cordyceps that will inhabit the Animal.
     */
    public void setCordyceps(Cordyceps newCordyceps) {
        cordyceps = newCordyceps;
    }

    /**
     * A method that makes the Rabbit move randomly.
     * The method puts nearby tiles into a list, then moves to a random tile within that list if
     * it is not empty and the Animal is in the world.
     * @param world the World the Animal will move in.
     */
    protected void randomMovement(World world) {
        Set<Location> neighbours = world.getEmptySurroundingTiles(getLocation(world));
        List<Location> listOfNeighbours = new ArrayList<>(neighbours);
        if (!listOfNeighbours.isEmpty() && world.contains(this)) {
            world.move(this, listOfNeighbours.get(r.nextInt(0, listOfNeighbours.size())));
        }
    }

    /**
     * A method that ticks up timeInWorld.
     * If timeInWorld is a multiple of 20, it will call newDay(), otherwise if it is a multiple of 10, it will call
     * newNight().
     * If the Animal's health or energy is equal to or below 0, it will call onAnimalDeath().
     * If the Animal is dead, the method will stop.
     * Calls dayLogic() during the day, and nightLogic() during the night.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    @Override
    public void act(World world) {
        timeInWorld++;

        if (timeInWorld % 20 == 0) newDay(world);
        else if (timeInWorld % 10 == 0) newNight(world);

        if (health <= 0 || energy <= 0) {
            onAnimalDeath(world);
        }

        if (dead) return;
        if (world.isDay()) dayLogic(world);
        if (world.isNight()) nightLogic(world);

    }

    /**
     * Abstract method that lets an Animal set a list of things to do during the day.
     * @param world the World the Animal is in.
     */
    public abstract void dayLogic(World world);

    /**
     * Abstract method that lets an Animal set a list of things to do during the night.
     * @param world the World the Animal is in.
     */
    public abstract void nightLogic(World world);

    /**
     * Method that decreases an Animal's health based on a set amount of damage.
     * @param damage the amount of damage the Animal will take.
     */
    //taking damage
    public void takeDamage(int damage) {
        health -= damage;
    }

    /**
     * Method that sets reproducedTonight, based on if the Animal has reproduced tonight or not.
     * @param value the boolean value of if the Animal has reproduced tonight or not.
     */
    public void setReproducedTonight(boolean value) {
        reproducedTonight = value;
    }

    /**
     * Method that returns true if the Animal has reproduced tonight.
     * @return true if the Animal has reproduced tonight.
     */
    public boolean getReproducedTonight() {
        return reproducedTonight;
    }

    /**
     * Method that calls pathfindToLocation() to find a direction for the Animal to move towards.
     * Checks for potentialObstacles in the direction, and if there is no obstacle or the obstacle is
     * nonBlocking, the Animal moves here.
     * @param world the World the Animal is in.
     * @param targetLocation the Location the Animal has to move towards.
     */
    public void moveTowards(World world, Location targetLocation) {
        Location direction = pathfindToLocation(world, targetLocation);
        Object potentialObstacle = world.getTile(direction);
        if (potentialObstacle == null || potentialObstacle instanceof NonBlocking) {
            world.move(this, direction);
        }
    }

    /**
     * Method that gets a direction for an Animal to move in, based on the Animal's Location and where it's
     * supposed to go. If there is an obstacle, the Animal will find a new Location to move in, which is a tile
     * in the intersection of the Animal and obstacle's set of surrounding tiles.
     * @param world the World the Animal is in.
     * @param targetLocation the Location the Animal has to move towards.
     * @return the direction for the Animal to move in.
     */
    public Location pathfindToLocation(World world, Location targetLocation) {
        Location currentLocation = getLocation(world);
        int xDiff = targetLocation.getX() - currentLocation.getX();
        int yDiff = targetLocation.getY() - currentLocation.getY();
        int xMovement = 0;
        int yMovement = 0;

        if (xDiff != 0) {
            xMovement = xDiff < 0 ? -1 : 1;
        }

        if (yDiff != 0) {
            yMovement = yDiff < 0 ? -1 : 1;
        }

        Location direction = new Location(currentLocation.getX() + xMovement, currentLocation.getY() + yMovement);

        Object obstacle = world.getTile(direction);
        if (obstacle != null && !(obstacle instanceof NonBlocking)) {
            Set<Location> nearbyBlocker = world.getSurroundingTiles(direction);
            Set<Location> nearbyAnimal = world.getSurroundingTiles(currentLocation);
            Set<Location> intersection = new HashSet<>(nearbyBlocker);
            intersection.retainAll(nearbyAnimal);

            List<Location> intersectionList = new ArrayList<>(intersection);

            int loopAmount = intersectionList.size();
            for (int i = 0; i < loopAmount; i++) {
                Location location = intersectionList.get(r.nextInt(0, intersectionList.size()));
                obstacle = world.getTile(location);
                if (obstacle == null || obstacle instanceof NonBlocking) {
                    return location;
                }
                intersectionList.remove(location);
            }
        }

        return direction;
    }
}
