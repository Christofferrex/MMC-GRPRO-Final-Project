package animals;

import abstractObjects.Animal;
import abstractObjects.Den;
import enums.FoodType;
import fungi.Cordyceps;
import structures.dens.WolfDen;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.Location;
import itumulator.world.World;
import structures.food.Carcass;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * An extension of the {@link Animal} class representing a Wolf. Wolves are pack animals that live together in {@link WolfDen} objects and don't stray too far away from each other. When night comes if the pack doesn't have a {@link WolfDen}, one wolf will create one and the rest will join it. They will all then pathfind to it, and attempt to reproduce if possible. If a wolf strays too far away from the pack, they will move towards to the closest wolf in their pack. Wolves eat carcasses from dead animals.
 */
public class Wolf extends Animal implements DynamicDisplayInformationProvider {
    private List<Wolf> pack;
    private WolfDen den;
    private boolean inDen;
    private Wolf closestPackmate;

    /**
     * Constructor that instantiates a new {@link Wolf} object.
     * @param energy The amount of energy the wolf should have. Wolves lose energy with age, and when it reaches 0, they die.
     * @param health The amount of health the wolf should have. If it reaches 0, the wolf dies.
     * @param age The age of the wolf. Determines whether the wolf should be displayed as a child, and whether they're able to reproduce.
     * @param cordyceps A {@link Cordyceps} object if the wolf should be created with cordyceps. Should be {@code null} if not.
     * @param inDen A boolean that determines whether the wolf is in it's {@link WolfDen} or not. Should be true if the wolf is born in the den, otherwise false.
     * @param den A {@link WolfDen} object that immediately sets the wolf's den if it's born inside of one. Should be the pack's den if born at night, otherwise {@code null}.
     */
    public Wolf(int energy, int health, int age, Cordyceps cordyceps, boolean inDen, WolfDen den) {
        super(energy, health, age, cordyceps);
        this.pack = new ArrayList<>();
        this.den = den;
        this.inDen = inDen;
        closestPackmate = null;
        foodType.add(FoodType.meat);
        largeAnimal = true;
    }

    /**
     * Sets the pack field of the {@link Wolf} object.
     * @param newPack The {@code List<Wolf>} that should be set as the pack in the {@link Wolf} object.
     */
    public void setPack(List<Wolf> newPack) {
        pack = new ArrayList<>(newPack);
    }

    /**
     * Adds a {@link Wolf} object to the pack field, which is an {@code ArrayList<Wolf>}.
     * @param wolf The {@link Wolf} object that should be added to the pack.
     */
    public void addToPack(Wolf wolf) {
        pack.add(wolf);
    }

    /**
     * Checks if a {@link Wolf} object is in the pack or not.
     * @param wolf The {@link Wolf} object we want to check is in the pack.
     * @return true if the wolf exists in the pack, otherwise false.
     */
    public boolean inPack(Wolf wolf) {
        return pack.contains(wolf);
    }

    /**
     * Removes a {@link Wolf} object from the pack.
     * @param wolf The {@link Wolf} object to be removed from the pack.
     */
    public void removeFromPack(Wolf wolf) {
        pack.remove(wolf);
    }

    /**
     * Gets the current size of the {@link Wolf} object's pack.
     * @return The size of the pack.
     */
    public int packSize() {
        return pack.size();
    }

    /**
     * Creates a new {@link Wolf} object and adds it to the pack field of every {@link Wolf} object in the pack.
     * @return The new {@link Wolf} object.
     */
    public Wolf createOffspring() {
        Wolf baby = new Wolf(5, 5, 0, null,true, den);
        List<Wolf> cachedPack = new ArrayList<>(pack);
        for (Wolf wolf : cachedPack) {
            wolf.addToPack(baby);
        }
        baby.setPack(pack);
        return baby;
    }

    /**
     * Calls the {@code onAnimalDeath()} method in the {@link Animal} class and removes itself from the pack field of every {@link Wolf} in its pack.
     * @param world The world the {@link Wolf} object is in.
     */
    @Override
    public void onAnimalDeath(World world) {
        super.onAnimalDeath(world);
        List<Wolf> cachedPack = new ArrayList<>(pack);
        for (Wolf wolf : cachedPack) {
            wolf.removeFromPack(this);
        }
    }

    /**
     * Returns the {@link Wolf} object's current {@link Location}. <br>If the wolf is inside of it's {@link WolfDen} it'll return the den's location, otherwise it will find it by calling the {@code getLocation()} method on the {@link World} object the wolf is a part of.
     * @param world The world that the {@link Wolf} object is a part of.
     * @return A {@link Location} object representing the {@link Wolf} object's current location.
     */
    public Location getLocation(World world) {
        return !inDen && world.contains(this) ? world.getLocation(this) : den.denLocation();
    }

    /**
     * Gets the {@link Wolf} object's {@link WolfDen}.
     * @return The {@link Wolf} object's {@link WolfDen} object.
     */
    public WolfDen getDen() {
        return den;
    }

    /**
     * Returns whether the {@link Wolf} object is inside of it's {@link WolfDen}.
     * @return true if the {@link Wolf} object is inside of it's {@link WolfDen}, otherwise false.
     */
    public boolean getInDen() {
        return inDen;
    }

    /**
     * Sets the correct image of the {@link Wolf} object. If the age is 2 or larger it'll be an adult wolf, otherwise it'll be a baby wolf. If the wolf is infected by {@link Cordyceps}, it'll display the image of the wolf with a mushroom on it's head.
     * @return A {@link DisplayInformation} object with the correct {@link Color} and imageKey value
     */
    @Override
    public DisplayInformation getInformation() {
        if (age >= 2) {
            if (cordyceps != null) {
                return new DisplayInformation(Color.red, "wolf-fungi");
            }
            return new DisplayInformation(Color.red, "wolf");
        }
        if (cordyceps != null) {
            return new DisplayInformation(Color.red, "wolf-fungi-small");
        }
        return new DisplayInformation(Color.red, "wolf-small");
    }

    /**
     * Contains all the logic the {@link Wolf} object should perform if it's daytime in the simulation.
     * <ol>
     *     <li>Attempts to leave the {@link WolfDen} if inside by calling {@link Wolf#leaveDenIfInside(World world)}</li>
     *     <li>Attacks a nearby {@link Animal} that isn't in the pack or eats from a nearby {@link Carcass} by calling {@link Wolf#attackOrEatNearby(World world)}.</li>
     *     <li>Navigates to pack if too far away by calling {@link Wolf#navigateToPack(World world)}.</li>
     *     <li>Moves randomly if didn't navigate to pack by calling {@link Wolf#randomMovement(World world)}.</li>
     * </ol>
     * @param world The {@link World} object that the {@link Wolf} object is a part of.
     */
    public void dayLogic(World world) {
        leaveDenIfInside(world);
        if (!world.contains(this)) return;
        if (inDen) return;

        attackOrEatNearby(world);

        if (navigateToPack(world)) return;
        randomMovement(world);
    }

    /**
     * Attempts to leave the {@link WolfDen} if the {@link Wolf} object is inside of it.
     * @param world The {@link World} object that the {@link Wolf} object is a part of.
     */
    public void leaveDenIfInside(World world) {
        if (inDen) {
            this.leaveDen(world);
        }
    }

    /**
     * Checks through all of the {@link Wolf} object's surrounding tiles and attacks any {@link Animal} object that isn't in the pack or eats from a {@link Carcass} object if the {@link Wolf} object hasn't eaten this day.
     * @param world The {@link World} object that the {@link Wolf} object is a part of.
     */
    public void attackOrEatNearby(World world) {
        Set<Location> neighboringTiles = world.getSurroundingTiles(getLocation(world));
        for (Location location : neighboringTiles) {
            Object potentialOpponent = world.getTile(location);
            if (potentialOpponent instanceof Animal enemy && !pack.contains(potentialOpponent)) {
                enemy.takeDamage(1);
                return;
            }
            else if (!hasEaten && potentialOpponent instanceof Carcass carcass) {
                carcass.damageStructure(1, world);
                eat();
                return;
            }
        }
    }

    /**
     * Checks if the {@link Wolf} object is too far away from the closest packmate and moves towards them if so.
     * @param world The {@link World} object that the {@link Wolf} object is a part of.
     * @return true if the {@link Wolf} object was too far away from the pack and has moved towards the closest packmate, and otherwise false.
     */
    public boolean navigateToPack(World world) {
        if (packSize() > 1 && smallestDistanceToPack(world) > 2) {
            moveTowards(world, closestPackmate.getLocation(world));
            return true;
        }
        return false;
    }

    /**
     * Contains all the logic the {@link Wolf} object should perform if it's nighttime in the simulation.
     * <ol>
     *     <li>If the {@link Wolf} object isn't in the {@link WolfDen} and the den isn't {@code null}, it moves towards the den and attempts to enter it by calling {@link Wolf#moveTowards(World, Location)} and {@link Wolf#enterNearbyDen(World)}</li>
     *     <li>If the {@link WolfDen} object is null, the {@link Wolf} object tries to search for and join a den, but if that fails, it creates its own by calling {@link Wolf#searchForAndJoinDen()} and {@link Wolf#digDen(World)}.</li>
     *     <li>Tries to reproduce if in the {@link WolfDen} by calling {@link Wolf#reproduceIfPossible(World)}.</li>
     * </ol>
     * @param world The {@link World} object that the {@link Wolf} object is a part of.
     */
    public void nightLogic(World world) {
        if (!inDen && den != null) { //Pathfind towards abstractObjects.Den
            moveTowards(world, den.denLocation());
            enterNearbyDen(world);
        } else if (den == null) { //Find or create abstractObjects.Den
            searchForAndJoinDen();
            if (den == null) this.digDen(world);
        } else { //Reproduction
            reproduceIfPossible(world);
        }
    }

    /**
     * Searches for the {@link Wolf} object's {@link WolfDen} on the tile the wolf is standing on and the surrounding tiles, and enters the den if it finds it.
     * @param world The {@link World} object that the {@link Wolf} object is a part of.
     */
    public void enterNearbyDen(World world) {
        Set<Location> surroundingTiles = world.getSurroundingTiles(getLocation(world));
        for (Location location : surroundingTiles) {
            if (world.getNonBlocking(location) == den || world.getNonBlocking(getLocation(world)) == den) {
                this.enterDen(world);
                break;
            }
        }
    }

    /**
     * Checks if  reproduction is available and does so if possible.
     * @param world The {@link World} object that the {@link Wolf} object is a part of.
     */
    public void reproduceIfPossible(World world) {
        if (den.reproductionAvailable()) {
            Wolf baby = this.createOffspring();
            world.add(baby);
            den.addDenizen(baby);
            den.animalEntering(baby);
        }
    }

    /**
     * Calculates which packmate is closest to the {@link Wolf} object, saves the reference in the field {@code closestPackmate} and returns the distance to the packmate.
     * @param world The {@link World} object that the {@link Wolf} object is a part of.
     * @return A double value representing the distance to the closest packmate.
     */
    public double smallestDistanceToPack(World world) {
        double smallestDistance = Double.MAX_VALUE;
        Location ownLocation = getLocation(world);
        for (Wolf wolf : pack) {
            if (wolf == this) continue;
            Location wolfLocation = wolf.getLocation(world);
            double distance = Math.sqrt(Math.pow((wolfLocation.getX() - ownLocation.getX()), 2) + Math.pow((wolfLocation.getY() - ownLocation.getY()), 2));
            if (distance < smallestDistance) {
                smallestDistance = distance;
                closestPackmate = wolf;
            }
        }
        return smallestDistance;
    }

    /**
     *Loops through the {@link Wolf} object's pack, and if one of it's packmates has a {@link WolfDen}, it adds itself to the den.
     */
    public void searchForAndJoinDen() {
        for (Wolf wolf : pack) {
            if (wolf.den != null) {
                den = wolf.den;
                den.addDenizen(this);
                return;
            }
        }
    }

    /**
     * Creates a new {@link WolfDen} object where the {@link Wolf} object is standing and adds itself to the den as long as it's not standing on another {@link Den} object.
     * @param world The {@link World} object that the {@link Wolf} object is a part of.
     */
    public void digDen(World world) {
        Location currentLocation = world.getLocation(this);
        Object potentialObstacle = world.getNonBlocking(currentLocation);
        if (!(potentialObstacle instanceof Den)) {
            den = new WolfDen(3, 8, new Location(currentLocation.getX(), currentLocation.getY()));
            den.addDenizen(this);
            if (potentialObstacle != null) world.delete(potentialObstacle);
            world.add(den);
            world.setTile(currentLocation, den);
        }
    }

    /**
     * The {@link Wolf} object enters it's {@link WolfDen} by removing itself from the {@link World} it belongs to, setting the {@code inDen} field to true and calling the {@link Den#animalEntering(Animal)} method.
     * @param world The {@link World} object that the {@link Wolf} object is a part of.
     */
    public void enterDen(World world) {
        world.remove(this);
        inDen = true;
        den.animalEntering(this);
    }

    /**
     * The {@link Wolf} object leaves it's {@link WolfDen} by placing itself on an empty tile surrounding its den if possible, setting the {@code inDen} field to false and calling the {@link Den#animalLeaving(Animal)} method.
     * @param world The {@link World} object that the {@link Wolf} object is a part of.
     */
    public void leaveDen(World world) {
        List<Location> emptySurroundings = new ArrayList<>(world.getEmptySurroundingTiles(den.denLocation()));
        if (emptySurroundings.isEmpty()) return;
        Location targetLocation = emptySurroundings.get(r.nextInt(0, emptySurroundings.size()));
        world.setTile(targetLocation, this);
        world.setCurrentLocation(targetLocation);
        inDen = false;
        den.animalLeaving(this);
    }
}