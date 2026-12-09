package abstractObjects;

import enums.FoodType;
import itumulator.world.World;
import structures.food.BerryBush;
import structures.food.Carcass;
import structures.food.Grass;

/**
 * Structure is an abstract class that represents non-living objects in the simulation. Objects like {@link Grass}, {@link Den}, {@link BerryBush} and {@link Carcass}.
 */
public abstract class Structure {
    protected int health;
    protected FoodType foodType;

    /**
     * {@link Structure}'s constructor, sets the health of the {@link Structure} object.
     * @param health The amount of health the {@link Structure} object should be instantiated with.
     */
    public Structure(int health) {
        this.health = health;
    }

    /**
     * @return the Structure's {@link FoodType} value.
     */
    public FoodType getFoodType() {
        return foodType;
    }

    /**
     * Damages the {@link Structure} object by the value of the damage parameter and deletes the object from the {@link World} if it's health reaches a value of 0 or lower.
     * @param damage The amount of damage that the structure should take.
     * @param w The {@link World} the structure is in.
     */
    public void damageStructure(int damage, World w) {
        health -= damage;
        if (health <= 0) {
            w.delete(this);
        }
    }
}
