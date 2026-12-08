package animals;

import abstractObjects.Animal;
import enums.FoodType;
import fungi.Cordyceps;
import itumulator.world.*;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import structures.food.BerryBush;
import structures.food.Carcass;

import java.util.*;
import java.util.List;
import java.awt.*;

public class Bear extends Animal implements DynamicDisplayInformationProvider{
    private int strength;
    private Location territoryCenter;
    private boolean sleeping;
    private Location preyLocation;

    /**
     * The Bear class' constructor, where it instantiates and initiates the class' and the super class' fields.
     * @param energy: an integer variable used in the super class (Animal) to dictate how much an animal can move every act
     * @param health: an integer variable used to track how much damage an animal can take before it dies.
     * @param age: an integer variable that tracks how long the animal has been in the world.
     * @param cordyceps:
     * @param territoryCenter: a Location variable, used to dictate the center of the bear's territory.
     */
    public Bear(int energy, int health, int age, Cordyceps cordyceps, Location territoryCenter){
        super(energy, health, age, cordyceps);
        foodType.add(FoodType.meat);
        foodType.add(FoodType.plant);
        strength = 2;
        largeAnimal = true;
        this.territoryCenter = territoryCenter;
        sleeping = false;
        preyLocation = null;

    }

    /**
     * method to find the bear's territory, used in other methods that require the physical limitations of the territory.
     * @param world: an object of the type World, used to find the tiles surrounding the territory center in a certain radius, that are within the bounds of the World.
     * @return: returns a Set data structure containing the Locations of the tiles that are within a certain radius of the territory center.
     */
    public Set<Location> territory(World world){
        Set<Location> area = world.getSurroundingTiles(territoryCenter, world.getSize()/4);
        area.add(territoryCenter);
        return area;
    }

    /**
     * method to call the super class' (Animal) act method, which contains method calls to the day- and nightLogic of the subclasses.
     * @param world providing details of the position on which the actor is currently located and much more.
     */
    public void act(World world) {
        super.act(world);
        isSleeping(world);
    }

    /**
     * method to dictate what the Bear will do while it is daytime in the World. If the Bear doesn't exist the method ends instantly.
     * dayLogic first makes a method call to check if the Bear needs to make a hunt method call, and if not then it will move around using randomMovement and try to eat things.
     * @param world: an object of the type World, used as arguments in method calls or to get the positions of objects relative to other objects.
     */
    public void dayLogic(World world){
        if(!world.contains(this)) return;

        boolean ate = false;
        if(isHunting(world, territory(world))){
            hunt(world);
        }else{for (int currentEnergy = energy == 0 ? 1 : energy; currentEnergy > 0; currentEnergy--) {
                if (!this.hasEaten) ate = findAndEatFood(world, world.getSurroundingTiles());
                if (!ate) randomMovement(world);
            }
        }
    }

    /**
     * the Bear has no nightLogic, as it is sleeping when it is nighttime.
     * @param world: would be used similarly to how it is used in dayLogic, but since the Bear has no nightLogic it is not used.
     */
    public void nightLogic(World world) {}

    /**
     * method to make the Bear move to a random tile, as long as the tile is directly beside the Bear and not outside the Bear's territory.
     * @param world: used to get the tiles surrounding the Bear's current location, and to move the Bear to a randomly selected tile, of the tiles available.
     */
    @Override
    protected void randomMovement(World world){
        Set<Location> neighbours = world.getEmptySurroundingTiles(getLocation(world));
        Set<Location> roaming = territory(world);
        neighbours.retainAll(roaming);
        List<Location> listOfNeighbours = new ArrayList<>(neighbours);
        if(!listOfNeighbours.isEmpty() && world.contains(this)){
            world.move(this, listOfNeighbours.get(r.nextInt(0, listOfNeighbours.size())));
        }
    }

    /**
     * method to check whether the surrounding tiles are an instance of Carcass or BerryBush, and if they are then it will eat, prioritizing eating instances of Carcass.
     * @param world: used to check what is on the neighbouring tiles, if there are any objects on those tiles.
     * @param neighbours: a set containing locations the Bear checks for food (Carcass' and BerryBushes).
     * @return: the method returns a true value if the Bear has found something and eaten it, else it will return false.
     */
    public boolean findAndEatFood(World world, Set<Location> neighbours){
        Carcass c = null;
        BerryBush bb = null;
        for(Location neighbour : neighbours){
            if(c == null && world.getTile(neighbour) instanceof Carcass carcass){
                c = carcass;
            }else if(bb == null && world.getTile(neighbour) instanceof BerryBush berryBush && berryBush.isBerriesAvailable()){
                bb = berryBush;
            }
        }
        if(c != null){
            this.eat();
            c.damageStructure(1, world);
            return true;
        }else if(bb != null){
            this.eat();
            bb.resetBerriesAvailable();
            return true;
        }
        return false;
    }

    /**
     *
     * @param world
     * @param territory
     * @return
     */
    public boolean isHunting(World world, Set<Location> territory){
        for(Location plot : territory){
            if(world.getTile(plot) instanceof Animal prey && prey != this){
                preyLocation = prey.getLocation(world);
                return true;
            }
        }
        return false;
    }

    public void hunt(World world) {
        moveTowards(world, preyLocation);
        Location bearLocation = this.getLocation(world);
        if(Math.abs(bearLocation.getX() - preyLocation.getX()) < 2 && Math.abs(bearLocation.getY() - preyLocation.getY()) < 2){
            if (world.getTile(preyLocation) instanceof Animal prey && prey != this) {
                prey.takeDamage(strength);
            }
        }
    }

    public void isSleeping(World world){
        if(world.isNight()){
            this.sleeping = true;
        }else{
            this.sleeping = false;
        }
    }

    @Override
    public void ageUp() {
        age++;
        if(this.age % 3 == 0){
            this.energyDown();
            strength++;
        }
    }

    @Override
    public DisplayInformation getInformation() {
        if(age >= 3) {
            if(sleeping) {
                if (cordyceps != null) {
                    return new DisplayInformation(Color.red, "bear-fungi-sleeping");
                }
                return new DisplayInformation(Color.red, "bear-sleeping");
            }
            if (cordyceps != null) {
                return new DisplayInformation(Color.red, "bear-fungi");
            }
            return new DisplayInformation(Color.red, "bear");
        }
        if(sleeping) {
            if (cordyceps != null) {
                return new DisplayInformation(Color.red, "bear-fungi-small-sleeping");
            }
            return new DisplayInformation(Color.red, "bear-small-sleeping");
        }
        if (cordyceps != null) {
            return new DisplayInformation(Color.red, "bear-fungi-small");
        }
        return new DisplayInformation(Color.red, "bear-small");
    }

    public Bear createOffspring(){
        return null; //will be changed if going in rut gets added, should be easy enough to change the methods that would need changing
    }

    public Location getLocation(World world) {
        if(world.contains(this)){return world.getLocation(this);}
        return null;
    }
}