package abstractObjects;

import enums.FoodType;
import itumulator.world.Location;
import itumulator.world.NonBlocking;

import java.util.ArrayList;
import java.util.List;


/**
 * The Den class is a Structure implementing the NonBlocking interface, used as a home for Animals to live and reproduce in at night.
 */
public abstract class Den extends Structure implements NonBlocking {
    protected int capacity;
    protected final Animal[] currentAnimals;
    protected List<Animal> denizens;
    protected Location location;

    /**
     * The Den class' constructor, where it instantiates and initiates the class' and the super class' fields.
     * @param health: used to designate how much damage this specific structure can take before it is destroyed.
     * @param capacity: used as a cap on how many animals can be inside the Den.
     * @param location: used to designate where in the world it will be placed, and will also be used for pathfinding purposes.
     */
    public Den(int health, int capacity, Location location) {
        super(health);
        this.capacity = capacity;
        currentAnimals = new Animal[capacity];
        denizens = new ArrayList<>();
        this.location = location;
        foodType = FoodType.none;
    }

    /**
     * used to add an Animal to a list containing all Animals that have this object designated as their home (denizens). If the Den is at max capacity, then the method ends instantly
     * @param animal: the Animal that gets added to the list of denizens.
     */
    public void addDenizen(Animal animal) {
        if (atFullCapacity()) return;
        denizens.add(animal);
    }

    /**
     * used to get the Den's capacity as an Integer.
     * @return: the Den's capacity as an Integer.
     */
    public int getCapacity() { return capacity; }

    /**
     * used to check whether a specific Animal is a denizen of the Den.
     * @param animal: the Animal searched for in the specific Den's list of denizens.
     * @return: returns true if the Animal is a denizen of the Den, otherwise it returns false.
     */
    public boolean isDenizen(Animal animal) {
        return denizens.contains(animal);
    }

    /**
     * removes a specific Animal from a Den's list of denizens.
     * @param animal: the Animal to be removed from the Den's list of denizens.
     */
    public void removeDenizen(Animal animal) {
        denizens.remove(animal);
    }

    /**
     * adds a specific Animal to the array of Animals that are currently inside the Den. Ends instantly if the Den is currently full.
     * @param animal: the Animal to be added to the array of Animals currently in the Den.
     */
    public void animalEntering(Animal animal){
        if(isFull()) return;
        for(int i = 0; i < currentAnimals.length; i++){
            if(currentAnimals[i] == null){
                currentAnimals[i] = animal;
                break;
            }
        }
    }

    /**
     * checks whether a given Animal is currently inside the Den.
     * @param animal: the Animal to be found.
     * @return: returns true if the Animal is currently inside the Den, otherwise it returns false.
     */
    public boolean animalInDen(Animal animal) {
        for (int i = 0; i < currentAnimals.length; i++) {
            if (currentAnimals[i] == animal) {
                return true;
            }
        }
        return false;
    }

    /**
     * removes a specific Animal to the array of Animals that are currently inside the Den.
     * @param animal: the Animal to be removed from the array of Animals that are currently inside the Den.
     */
    public void animalLeaving(Animal animal){
        for(int i = 0; i < currentAnimals.length; i++){
            if(currentAnimals[i] == animal){
                currentAnimals[i] = null;
                break;
            }
        }
    }

    /**
     * used to check whether the Den is currently filled with animal.
     * @return: returns false if an index in the array of Animals that are currently inside the Den is null, otherwise it returns true.
     */
    public boolean isFull(){
        for(int i = 0; i < currentAnimals.length; i++) {
            if (currentAnimals[i] == null){
                return false;
            }
        }
        return true;
    }

    /**
     * used to check if the amount of animals, that consider the Den their home, is the same as the maximum amount of animals the Den can house.
     * @return: returns true if the amount of animals, that consider the Den their home, is the same as the maximum amount of animals the Den can house, otherwise it returns false.
     */
    public boolean atFullCapacity() {
        return denizens.size() == capacity;
    }

    /**
     * used to check whether there are enough Animals in the Den, for them to reproduce. it also checks whether they haven't reproduced this day, and if they are old enough, before  it marks the animals as having reproduced.
     * @return: if there are enough animals that live up to the criteria for reproduction, then it marks them as having reproduced, and it returns true, otherwise it only returns false.
     */
    public boolean reproductionAvailable() {
        if (animalAmount() < 2) return false;
        int animalsReady = 0;
        List<Animal> readyAnimals = new ArrayList<>();
        for (Animal animal : currentAnimals) {
            if (animal != null && !animal.getReproducedTonight() && animal.age >= 2) {
                animalsReady++;
                readyAnimals.add(animal);
            }
        }
        if (animalsReady >= 2) {
            readyAnimals.get(0).setReproducedTonight(true);
            readyAnimals.get(1).setReproducedTonight(true);
            return true;
        }
        return false;
    }

    /**
     * used to get the Location of the Den, for the purposes of pathfinding.
     * @return: returns the Location of the Den.
     */
    public Location denLocation(){
        return location;
    }

    /**
     * used to check the amount of Animals currently inside the Den.
     * @return: returns the amount of Animals currently inside the Den as an Integer.
     */
    public int animalAmount() {
        int amount = 0;
        for(int i = 0; i < currentAnimals.length; i++){
            if(currentAnimals[i] != null){
                amount++;
            }
        }
        return amount;
    }
}