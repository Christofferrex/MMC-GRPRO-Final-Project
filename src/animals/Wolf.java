package animals;

import abstractObjects.Animal;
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

public class Wolf extends Animal implements DynamicDisplayInformationProvider {
    private List<Wolf> pack;
    private WolfDen den;
    private boolean inDen;
    private Wolf closestPackmate;

    public Wolf(int energy, int health, int age, Cordyceps cordyceps, boolean inDen, WolfDen den) {
        super(energy, health, age, cordyceps);
        this.pack = new ArrayList<>();
        this.den = den;
        this.inDen = inDen;
        closestPackmate = null;
        foodType.add(FoodType.meat);
        largeAnimal = true;
    }

    public void setPack(List<Wolf> newPack) {
        pack = new ArrayList<>(newPack);
    }

    public void addToPack(Wolf wolf) {
        pack.add(wolf);
    }

    public boolean inPack(Wolf wolf) { return pack.contains(wolf); }

    public void removeFromPack(Wolf wolf) {
        pack.remove(wolf);
    }

    public int packSize() { return pack.size(); }

    public Wolf createOffspring() {
        Wolf baby = new Wolf(5, 5, 0, null,true, den);
        List<Wolf> cachedPack = new ArrayList<>(pack);
        for (Wolf wolf : cachedPack) {
            wolf.addToPack(baby);
        }
        baby.setPack(pack);
        return baby;
    }

    @Override
    public void onAnimalDeath(World world) {
        super.onAnimalDeath(world);
        List<Wolf> cachedPack = new ArrayList<>(pack);
        for (Wolf wolf : cachedPack) {
            wolf.removeFromPack(this);
        }
    }

    public Location getLocation(World world) {
        return !inDen && world.contains(this) ? world.getLocation(this) : den.denLocation();
    }

    public WolfDen getDen() { return den; }

    public boolean getInDen() { return inDen; }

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

    public void dayLogic(World world) {
        leaveDenIfInside(world);
        if (!world.contains(this)) return;
        if (inDen) return;

        attackOrEatNearby(world);

        if (navigateToPack(world)) return;
        randomMovement(world);
    }

    public void leaveDenIfInside(World world) {
        if (inDen) {
            this.leaveDen(world);
            if (inDen) return;
            if (!den.isDenizen(this)) {
                den = null;
            }
        }
    }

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

    public boolean navigateToPack(World world) {
        if (packSize() > 1 && smallestDistanceToPack(world) > 2) {
            moveTowards(world, closestPackmate.getLocation(world));
            return true;
        }
        return false;
    }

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

    public void enterNearbyDen(World world) {
        moveTowards(world, den.denLocation());
        Set<Location> surroundingTiles = world.getSurroundingTiles(getLocation(world));
        for (Location location : surroundingTiles) {
            if (world.getNonBlocking(location) == den || world.getNonBlocking(getLocation(world)) == den) {
                this.enterDen(world);
                break;
            }
        }
    }

    public void reproduceIfPossible(World world) {
        if (den.reproductionAvailable()) {
            Wolf baby = this.createOffspring();
            world.add(baby);
            den.addDenizen(baby);
            den.animalEntering(baby);
        }
    }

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

    public void searchForAndJoinDen() {
        for (Wolf wolf : pack) {
            if (wolf.den != null) {
                den = wolf.den;
                den.addDenizen(this);
                return;
            }
        }
    }

    public void digDen(World world) {
        Location currentLocation = world.getLocation(this);
        Object potentialObstacle = world.getNonBlocking(currentLocation);
        if (!(potentialObstacle instanceof WolfDen)) {
            den = new WolfDen(3, 8, new Location(currentLocation.getX(), currentLocation.getY()));
            den.addDenizen(this);
            if (potentialObstacle != null) world.delete(potentialObstacle);
            world.add(den);
            world.setTile(currentLocation, den);
        }
    }

    public void enterDen(World world) {
        world.remove(this);
        inDen = true;
        den.animalEntering(this);
    }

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