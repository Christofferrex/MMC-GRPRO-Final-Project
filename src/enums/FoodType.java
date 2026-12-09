package enums;

import abstractObjects.Animal;
import abstractObjects.Structure;

/**
 * An enum used to distinguish which types of food {@link Animal} classes are able to eat, and which types of food {@link Structure} classes belong to. <p>Has the values "none", "plant" and "meat".
 */
public enum FoodType {
    none,
    plant,
    meat,
}
