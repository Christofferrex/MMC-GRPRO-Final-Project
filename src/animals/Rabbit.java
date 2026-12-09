package animals;

import java.awt.*;
import java.util.*;
import java.util.List;

import abstractObjects.Animal;
import abstractObjects.Den;
import abstractObjects.Structure;
import enums.FoodType;
import fungi.Cordyceps;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.*;
import structures.dens.Burrow;

/**
 * The Rabbit class adds a Rabbit to the world. The Rabbit can move around randomly, towards Grass or towards Burrows.
 * Rabbits eat Grass and sleep in Burrows during the night. At nighttime, the Rabbits are capable of reproducing
 * if there are a sufficient amount of Rabbits in the Burrow at the same time.
 * Rabbits can either dig Burrows or find other Burrows to join.
 */
public class Rabbit extends Animal implements DynamicDisplayInformationProvider {
    private boolean inBurrow;
    private Burrow burrow;

    /**
     * Initializes a Rabbit in the World with a set energy, health, age and cordyceps. Rabbit also
     * sets inBurrow and the Rabbits personal Burrow. Rabbit's foodType is set to plants and Rabbit is
     * set to not being a largeAnimal.
     * @param energy the Rabbit's energy.
     * @param health the Rabbit's health.
     * @param age the Rabbit's age (starts at 0).
     * @param cordyceps the Rabbit's Cordyceps.
     * @param inBurrow true if the Rabbit is in a Burrow.
     * @param burrow the Rabbit's personal Burrow.
     */
    public Rabbit(int energy, int health, int age, Cordyceps cordyceps, boolean inBurrow, Burrow burrow) {
        super(energy, health, age, cordyceps);
        this.inBurrow = inBurrow;
        this.burrow = burrow;
        foodType.add(FoodType.plant);
        largeAnimal = false;
    }

    /**
     * Method that spawns a new Rabbit, keep in mind it is not yet added or placed in to the World.
     * @return a new Rabbit
     */
    public Rabbit createOffspring() {
        return new Rabbit(5, 3, 0, null, true, burrow);
    }

    /**
     * Method that calls its super method, which deletes the Rabbit from the world and places a Carcass.
     * method also removes the Rabbit from the Burrow's list of denizens, makes the Rabbit leave the Burrow
     * and sets the personal Burrow to null.
     * @param world to remove the Rabbit from the World.
     */
    @Override
    public void onAnimalDeath(World world) {
        super.onAnimalDeath(world);
        if (burrow != null) {
            burrow.removeDenizen(this);
            burrow.animalLeaving(this);
        }
    }

    /**
     * @param world to find the Location of the Rabbit.
     * @return the Location of the Rabbit in the World if it's not in a Burrow, otherwise the Location of the Burrow.
     */
    public Location getLocation(World world) {
        return !inBurrow && world.contains(this) ? world.getLocation(this) : burrow.denLocation();
    }

    /**
     * Method that changes the Rabbit's DisplayInformation in the World, to show its size and if it has Cordyceps,
     * based on the Rabbit's age, and if it has Cordyceps or not.
     * @return the DisplayInformation for the Rabbit.
     */
    @Override
    public DisplayInformation getInformation() {
        if (age >= 2) {
            if (cordyceps != null) {
                return new DisplayInformation(Color.red, "rabbit-large-fungi");
            }
            return new DisplayInformation(Color.blue, "rabbit-large");
        }
        if (cordyceps != null) {
            return new DisplayInformation(Color.red, "rabbit-fungi-small");
        }
        return new DisplayInformation(Color.blue, "rabbit-small");
    }

    /**
     * Method that runs during the day. The Rabbit leaves it's Burrow if it is in one, and
     * the makes sure that the Rabbit is in the World. The Rabbit will then move based on its energy.
     * If the Rabbit has not eaten, it will call findAndEatFood(), otherwise it will call randomMovement().
     * @param world the World the Rabbit moves in.
     */
    public void dayLogic(World world) {
        //leaves it's burrow if the rabbit is in one
        leaveDenIfInside(world);

        //Ensures rabbit is in the world
        if (!world.contains(this)) return;
        if (inBurrow) return;

        for (int currentEnergy = energy == 0 ? 1 : energy; currentEnergy > 0; currentEnergy--) {
            boolean ate = false;
            if (!this.hasEaten) ate = findAndEatFood(world, world.getEmptySurroundingTiles());
            if (!ate) randomMovement(world);
        }
    }

    /**
     * Method that calls leaveBurrow() if the Rabbit is currently in one.
     * If the Rabbit isn't a denizen of this Burrow yet, its Burrow will be set to null, to ensure Rabbits born
     * in a Burrow that is at full capacity will not search for this Burrow, but instead look
     * for a different one.
     * @param world the World the Burrow is in.
     */
    public void leaveDenIfInside(World world) {
        if (inBurrow) {
            this.leaveBurrow(world);
            if (inBurrow) return;
            if (!burrow.isDenizen(this)) {
                burrow = null;
            }
        }
    }

    /**
     * Method that runs during the night. If the Rabbit isn't in a Burrow, but it has one, it will call moveTowards()
     * to move to the Burrow.
     * If the Rabbit doesn't have a personal Burrow it will call searchForAndJoinBurrow, to find one.
     * If the Rabbit can't find a Burrow, it will call digBurrow to make its own.
     * The method also calls enterNearbyDen() if the Rabbit isn't in a Burrow, to make the Rabbit enter
     * a nearby Burrow.
     * If the Rabbit is in a Burrow, it will call reproduceIfPossible() to make another Rabbit, if possible.
     * @param world the World the Rabbit moves in.
     */
    public void nightLogic(World world) {
        if (!inBurrow && burrow != null) { //Pathfind towards structures.dens.Burrow
            moveTowards(world, burrow.denLocation());
        } else if (burrow == null) { //Find or create structures.dens.Burrow
            searchForAndJoinBurrow(world, 3);
            if (burrow == null) this.digBurrow(world);
        }

        //enters a burrow if the rabbit is on top of, or next to, one and its night
        if (!inBurrow && burrow != null) {
            enterNearbyDen(world);
        } else if (inBurrow) { //animals.Rabbit breeds in structures.dens.Burrow
            reproduceIfPossible(world);
        }
    }

    /**
     * Method that checks the Rabbits surroundings for a Burrow and then calls enterBurrow() if there is one nearby.
     * @param world the World the Burrow is in.
     */
    public void enterNearbyDen(World world) {
        Set<Location> surroundingTiles = world.getSurroundingTiles(getLocation(world));
        for (Location location : surroundingTiles) {
            if (world.getNonBlocking(location) == burrow || world.getNonBlocking(getLocation(world)) == burrow) {
                this.enterBurrow(world);
                break;
            }
        }
    }

    /**
     * Method that checks if the Rabbits current Burrow is available for the Rabbit to reproduce, in which
     * it calls createOffspring() to make a baby Rabbit, which is then added to the World and the Burrow.
     * @param world the World the Burrow and Rabbit are in.
     */
    public void reproduceIfPossible(World world) {
        if (burrow.reproductionAvailable()) {
            Rabbit baby = this.createOffspring();
            world.add(baby);
            burrow.addDenizen(baby);
            burrow.animalEntering(baby);
        }
    }

    /**
     * Method that searches the Rabbits surroundings to look for a valid food source. If a nonBlocking tile
     * is found, the Rabbit will move here, check if it's a Structure that the Rabbit can eat from and if true,
     * the Rabbit will call damageStructure() to damage the food source and then eat().
     * @param world the World the Rabbit and Food is in.
     * @param neighbours the Rabbits nearby tiles.
     * @return true if the Rabbit successfully eats.
     */
    public boolean findAndEatFood(World world, Set<Location> neighbours) {
        for (Location neighbour : neighbours) {
            if (world.containsNonBlocking(neighbour) && world.getTile(neighbour) instanceof NonBlocking) {
                world.move(this, neighbour);
                if (world.getNonBlocking(neighbour) instanceof Structure structure && foodType.contains(structure.getFoodType())) {
                    structure.damageStructure(1, world);
                    this.eat();
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Method that checks a certain radius around the Rabbit to find Burrows that are not full.
     * If a Burrow is found, the Rabbit's personal Burrow will be set to this one, and addDenizen() will be called,
     * which adds the Rabbit to this Burrow's denizens.
     * @param world the World the Rabbit and Burrow is in.
     * @param searchRadius the Rabbit's radius for searching.
     */
    public void searchForAndJoinBurrow(World world, int searchRadius) {
        Set<Location> surroundingTiles = world.getSurroundingTiles(getLocation(world), searchRadius);
        for (Location location : surroundingTiles) {
            if (world.getNonBlocking(location) instanceof Burrow foundBurrow && !foundBurrow.atFullCapacity()) {
                burrow = foundBurrow;
                burrow.addDenizen(this);
                break;
            }
        }
    }

    /**
     * Method that checks the Rabbits current Location, to see if it's a valid place to dig a Burrow.
     * If true, a new Burrow will be added and placed in to the World, and addDenizen will be called, to add the Rabbit as a denizen
     * of this Burrow.
     * Burrows can also be placed on Grass or Fungi, which is then removed.
     * @param world the World the Rabbit is in.
     */
    //code to check if the rabbit can dig a burrow, then it digs one
    public void digBurrow(World world) {
        Location currentLocation = world.getLocation(this);
        Object potentialObstacle = world.getNonBlocking(currentLocation);
        if (!(potentialObstacle instanceof Den)) {
            burrow = new Burrow(3, 3, new Location(currentLocation.getX(), currentLocation.getY()));
            burrow.addDenizen(this);
            if (potentialObstacle != null) world.delete(potentialObstacle);
            world.add(burrow);
            world.setTile(currentLocation, burrow);
        }
    }

    /**
     * Method that makes a Rabbit enter a Burrow, which removes the Rabbit from the world, sets inBurrow to true
     * and calls animalEntering() to add the animal to the Burrow currently.
     * @param world the World the Rabbit and Burrow is in.
     */
    //code for when the rabbit enters a burrow
    public void enterBurrow(World world) {
        world.remove(this);
        inBurrow = true;
        burrow.animalEntering(this);
    }

    /**
     * Method that makes a Rabbit leave a Burrow. First checks if there's an empty tile around the Burrow, and
     * if there is, the Rabbit is placed on a random tile within that list of empty tiles.
     * inBurrow is set to false, and animalLeaving() is called to remove the Rabbit from the burrow fully.
     * @param world the World the Burrow is in.
     */
    //code for when the rabbit leaves a burrow
    public void leaveBurrow(World world) {
        List<Location> emptySurroundings = new ArrayList<>(world.getEmptySurroundingTiles(burrow.denLocation()));
        if (emptySurroundings.isEmpty()) return;
        Location targetLocation = emptySurroundings.get(r.nextInt(0, emptySurroundings.size()));
        world.setTile(targetLocation, this);
        world.setCurrentLocation(targetLocation);
        inBurrow = false;
        burrow.animalLeaving(this);
    }

    /**
     * Method that gets the Rabbit's energy.
     * @return the Rabbit's energy.
     */
    //get the rabbits max energy
    public int getEnergy() {
        return energy;
    }

    /**
     * Method that gets the Rabbit's health.
     * @return the Rabbit's health.
     */
    //get the rabbits health
    public int getHealth() {
        return health;
    }

    /**
     * Method that gets the Rabbit's personal Burrow.
     * @return the Rabbit's personal Burrow.
     */
    public Burrow getBurrow() {
        return burrow;
    }
}