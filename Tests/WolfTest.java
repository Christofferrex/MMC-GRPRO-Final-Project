import animals.Wolf;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import structures.food.Carcass;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WolfTest {
    World w;
    List<Wolf> wolves;

    @BeforeEach
    void setUp() {
        w = new World(20);
        wolves = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            wolves.add(new Wolf(1, 2, 2, null, false, null));
        }

        for (int i = 0; i < 5; i++) {
            Wolf wolf = wolves.get(i);
            wolf.setPack(wolves);
            w.add(wolf);
            w.setTile(new Location(7 + i, 7 + i), wolf);
        }
    }

    @AfterEach
    void tearDown() {
        w = null;
        wolves = null;
    }

    @Test
    void createOffspring() {
        Wolf baby = wolves.getFirst().createOffspring();
        for (Wolf wolf : wolves) {
            assertTrue(wolf.inPack(baby));
        }
    }

    @Test
    void onAnimalDeath() {
        Wolf firstWolf = wolves.getFirst();
        firstWolf.onAnimalDeath(w);
        for (Wolf wolf : wolves) {
            assertFalse(wolf.inPack(firstWolf));
        }
    }

    @Test
    void getLocation() {
        Wolf firstWolf = wolves.getFirst();
        Location firstWolfLocation = firstWolf.getLocation(w);
        assertTrue(firstWolfLocation.getX() == 7 && firstWolfLocation.getY() == 7);
        assertTrue(firstWolfLocation.getX() == w.getLocation(firstWolf).getX() && firstWolfLocation.getY() == w.getLocation(firstWolf).getY());

        firstWolf.digDen(w);
        firstWolf.enterDen(w);
        firstWolfLocation = firstWolf.getLocation(w);
        assertSame(firstWolfLocation, firstWolf.getDen().denLocation());
    }

    @Test
    void leaveDenIfInside() {
        //Leaves den during the day
        Wolf firstWolf = wolves.getFirst();
        firstWolf.digDen(w);
        firstWolf.enterDen(w);
        assertTrue(firstWolf.getInDen());
        firstWolf.leaveDenIfInside(w);
        assertFalse(firstWolf.getInDen());

        //Leaves den if full
        firstWolf.enterDen(w);
        firstWolf.getDen().removeDenizen(firstWolf);
        for (int i = 0; i < firstWolf.getDen().getCapacity(); i++) {
            firstWolf.getDen().addDenizen(wolves.get(1));
        }
        firstWolf.leaveDenIfInside(w);
        assertNull(firstWolf.getDen());
    }

    @Test
    void attackOrEatNearby() {
        //Attacking only enemies
        Wolf firstWolf = wolves.getFirst();
        w.move(firstWolf, new Location(0, 0));
        Wolf newWolf = new Wolf(1, 2, 0, null, false, null);
        w.add(newWolf);
        w.setTile(new Location(1, 0), newWolf);
        assertEquals(2, newWolf.getHealth());
        firstWolf.attackOrEatNearby(w);
        assertEquals(1, newWolf.getHealth());
        w.delete(newWolf);
        Wolf secondWolf = wolves.get(1);
        w.move(firstWolf, new Location(0, 0));
        w.move(secondWolf, new Location(1, 0));
        assertEquals(2, secondWolf.getHealth());
        firstWolf.attackOrEatNearby(w);
        assertEquals(2, secondWolf.getHealth());

        //Eating carcasses
        setUp();
        firstWolf = wolves.getFirst();
        w.move(firstWolf, new Location(0, 0));
        Carcass carcass =  new Carcass(2, true, null);
        w.add(carcass);
        w.setTile(new Location(1, 0), carcass);
        assertEquals(2, carcass.getHealth());
        assertFalse(firstWolf.getHasEaten());
        assertEquals(2, firstWolf.getHealth());
        firstWolf.attackOrEatNearby(w);
        assertEquals(1, carcass.getHealth());
        assertTrue(firstWolf.getHasEaten());
        assertEquals(3, firstWolf.getHealth());
    }

    @Test
    void navigateToPack() {
        //Moving closer to pack if too far
        Wolf firstWolf = wolves.getFirst();
        w.move(firstWolf, new Location(0, 0));
        Wolf secondWolf = wolves.get(1);
        w.move(secondWolf, new Location(3, 0));
        double smallestDistance1 = firstWolf.smallestDistanceToPack(w);
        assertTrue(smallestDistance1 > 2);
        firstWolf.navigateToPack(w);
        double smallestDistance2 = firstWolf.smallestDistanceToPack(w);
        assertTrue(smallestDistance1 > smallestDistance2);
    }

    @Test
    void enterNearbyDen() {
        //Enters den at night
        Wolf firstWolf = wolves.getFirst();
        firstWolf.digDen(w);
        assertFalse(firstWolf.getInDen());
        firstWolf.enterNearbyDen(w);
        assertTrue(firstWolf.getInDen());
    }

    @Test
    void reproduceIfPossible() {
        //Breeds at night if conditions met
        Wolf firstWolf = wolves.getFirst();
        w.setNight();
        firstWolf.digDen(w);
        firstWolf.enterDen(w);
        assertEquals(5, firstWolf.packSize());
        firstWolf.reproduceIfPossible(w);
        assertEquals(5, firstWolf.packSize());
        Wolf secondWolf = wolves.get(1);
        secondWolf.searchForAndJoinDen();
        secondWolf.enterDen(w);
        firstWolf.reproduceIfPossible(w);
        assertEquals(6, firstWolf.packSize());
    }


    @Test
    void smallestDistanceToPack() {
        Wolf w1 = wolves.getFirst();
        Wolf w2 = wolves.get(1);
        Wolf w3 = wolves.get(2);

        w.move(w1, new Location(0, 0));
        w.move(w2, new Location(1, 0));

        assertEquals(1, w1.smallestDistanceToPack(w));

        w.move(w3, new Location(2, 0));
        assertEquals(1, w1.smallestDistanceToPack(w));

        w.move(w2, new Location(3, 0));
        assertEquals(2, w1.smallestDistanceToPack(w));
    }

    @Test
    void searchForAndJoinDen() {
        Wolf firstWolf = wolves.getFirst();
        Wolf secondWolf = wolves.get(1);

        assertNull(firstWolf.getDen());
        assertNull(secondWolf.getDen());
        firstWolf.digDen(w);
        assertNotNull(firstWolf.getDen());
        assertNull(secondWolf.getDen());

        secondWolf.searchForAndJoinDen();
        assertNotNull(secondWolf.getDen());
    }

    @Test
    void digDen() {
        Wolf firstWolf = wolves.getFirst();
        firstWolf.digDen(w);
        assertNotNull(firstWolf.getDen());
    }

    @Test
    void enterDen() {
        Wolf firstWolf = wolves.getFirst();
        firstWolf.digDen(w);
        firstWolf.enterDen(w);
        assertTrue(firstWolf.getInDen());
    }

    @Test
    void leaveDen() {
        Wolf firstWolf = wolves.getFirst();
        firstWolf.digDen(w);
        firstWolf.enterDen(w);
        assertTrue(firstWolf.getInDen());
        firstWolf.leaveDen(w);
        assertFalse(firstWolf.getInDen());
        assertNotSame(firstWolf.getLocation(w), firstWolf.getDen().denLocation());
    }
}