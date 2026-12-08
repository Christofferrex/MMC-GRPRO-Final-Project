import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
            public void onAnimalDeath(World world) {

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
        assertEquals(1, a.age);
        assertEquals(3, a.energy);
        a.ageUp();
        assertEquals(2, a.age);
        assertEquals(2., a.energy);
    }

    @Test
    void energyDown() {
        a.energyDown();
        assertEquals(2, a.energy);
    }

    @Test
    void eat() {
        a.eat();
        assertTrue(a.hasEaten);
        assertEquals(4,a.health);
    }

    @Test
    void starve() {
        a.starve();
        assertEquals(2,a.health);
    }

    @Test
    void takeDamage() {
        a.takeDamage(2);
        assertEquals(1,a.health);
    }

    @Test
    void removalOnDeath() {
        a.takeDamage(3);
        a.act(w);
        assertFalse(w.contains(a));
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