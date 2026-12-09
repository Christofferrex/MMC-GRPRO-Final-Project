package animals;

import java.awt.*;
import java.util.*;
import java.util.List;

import abstractObjects.Animal;
import abstractObjects.Structure;
import enums.FoodType;
import fungi.Cordyceps;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.world.*;
import structures.dens.Burrow;

public class Rabbit extends Animal implements DynamicDisplayInformationProvider {
    private boolean inBurrow;
    private Burrow burrow;

    public Rabbit(int energy, int health, int age, Cordyceps cordyceps, boolean inBurrow, Burrow burrow) {
        super(energy, health, age, cordyceps);
        this.inBurrow = inBurrow;
        this.burrow = burrow;
        foodType.add(FoodType.plant);
        largeAnimal = false;
    }

    public Rabbit createOffspring() {
        return new Rabbit(5, 3, 0, null, true, burrow);
    }

    @Override
    public void onAnimalDeath(World world) {
        super.onAnimalDeath(world);
        if (burrow != null) {
            burrow.removeDenizen(this);
            burrow.animalLeaving(this);
        }
    }

    public Location getLocation(World world) {
        return !inBurrow && world.contains(this) ? world.getLocation(this) : burrow.denLocation();
    }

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

    public void leaveDenIfInside(World world) {
        if (inBurrow) {
            this.leaveBurrow(world);
            if (inBurrow) return;
            if (!burrow.isDenizen(this)) {
                burrow = null;
            }
        }
    }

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

    public void enterNearbyDen(World world) {
        Set<Location> surroundingTiles = world.getSurroundingTiles(getLocation(world));
        for (Location location : surroundingTiles) {
            if (world.getNonBlocking(location) == burrow || world.getNonBlocking(getLocation(world)) == burrow) {
                this.enterBurrow(world);
                break;
            }
        }
    }

    public void reproduceIfPossible(World world) {
        if (burrow.reproductionAvailable()) {
            Rabbit baby = this.createOffspring();
            world.add(baby);
            burrow.addDenizen(baby);
            burrow.animalEntering(baby);
        }
    }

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

    //code to check if the rabbit can dig a burrow, then it digs one
    public void digBurrow(World world) {
        Location currentLocation = world.getLocation(this);
        Object potentialObstacle = world.getNonBlocking(currentLocation);
        if (!(potentialObstacle instanceof Burrow)) {
            burrow = new Burrow(3, 3, new Location(currentLocation.getX(), currentLocation.getY()));
            burrow.addDenizen(this);
            if (potentialObstacle != null) world.delete(potentialObstacle);
            world.add(burrow);
            world.setTile(currentLocation, burrow);
        }
    }

    //code for when the rabbit enters a burrow
    public void enterBurrow(World world) {
        world.remove(this);
        inBurrow = true;
        burrow.animalEntering(this);
    }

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

    //get the rabbits max energy
    public int getEnergy() {
        return energy;
    }

    //get the rabbits health
    public int getHealth() {
        return health;
    }

    public Burrow getBurrow() {
        return burrow;
    }
}