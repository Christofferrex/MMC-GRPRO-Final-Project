import abstractObjects.Animal;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import structures.food.BerryBush;
import structures.food.Carcass;

import static org.junit.jupiter.api.Assertions.*;

class AnimalTest {
    World w;
    Animal a;
    BerryBush bb;
    Location la;
    Location lt;

    @BeforeEach
    void setUp() {
        w = new World(5);
        a = new Animal(3,3,0, null) {
            @Override
            public Object createOffspring() {
                return null;
            }

            @Override
            public Location getLocation(World world) {
                return la;
            }

            @Override
            public void dayLogic(World world) {

            }

            @Override
            public void nightLogic(World world) {

            }
        };
        la = new Location(0,0);
        lt = new Location(2,2);
        w.add(a);
        w.setTile(la,a);
        bb = new BerryBush(1);
        w.add(bb);
    }

    @Test
    void ageUp() {
        a.ageUp();
        assertEquals(1, a.getAge());
        assertEquals(3, a.getEnergy());
        a.ageUp();
        assertEquals(2, a.getAge());
        assertEquals(2., a.getEnergy());
    }

    @Test
    void energyDown() {
        a.energyDown();
        assertEquals(2, a.getEnergy());
    }

    @Test
    void eat() {
        a.eat();
        assertTrue(a.getHasEaten());
        assertEquals(4,a.getHealth());
    }

    @Test
    void starve() {
        a.starve();
        assertEquals(2,a.getHealth());
    }

    @Test
    void takeDamage() {
        a.takeDamage(2);
        assertEquals(1,a.getHealth());
    }

    @Test
    void onAnimalDeath() {
        a.onAnimalDeath(w);
        assertFalse(w.contains(a));
        assertInstanceOf(Carcass.class, w.getTile(la));
    }

    @Test
    void moveTowards() {
        for (int i = 0; i < 2; i++) {
            a.moveTowards(w,lt);
            la = w.getLocation(a);
        }
        assertEquals(lt.getX(), w.getLocation(a).getX());
        assertEquals(lt.getY(), w.getLocation(a).getX());
    }

    @Test
    void moveTowardsBlocking() {
        w.setTile(new Location(1,1),bb);
        for (int i = 0; i < 3; i++) {
            a.moveTowards(w,lt);
            la = w.getLocation(a);
        }
        assertEquals(lt.getX(), w.getLocation(a).getX());
        assertEquals(lt.getY(), w.getLocation(a).getX());
    }
}