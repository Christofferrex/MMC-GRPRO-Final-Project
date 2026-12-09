import animals.Rabbit;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import structures.dens.Burrow;
import structures.food.Grass;

import static org.junit.jupiter.api.Assertions.*;

class RabbitTest {
    World w;
    Rabbit r;

    @BeforeEach
    void setUp() {
        w = new World(5);
        r = new Rabbit(3,3,2,null,false,null);
        Location l = new Location(0,0);
        w.add(r);
        w.setTile(l, r);
    }

    @AfterEach
    void tearDown() {
        w = null;
        r = null;
    }

    @Test
    void digBurrow() {
        r.digBurrow(w);
        assertNotNull(r.getBurrow());
    }

    @Test
    void enterBurrow() {
        r.digBurrow(w);
        r.enterBurrow(w);
        assertFalse(w.isOnTile(r));
    }

    @Test
    void leaveBurrow() {
        r.digBurrow(w);
        r.enterBurrow(w);
        r.leaveBurrow(w);
        assertTrue(w.isOnTile(r));
    }

    @Test
    void searchForAndJoinBurrow() {
        r.searchForAndJoinBurrow(w, 1);
        assertNull(r.getBurrow());
        Burrow burrow = new Burrow(1, 1, new Location(2, 0));
        w.add(burrow);
        w.setTile(new Location(2, 0), burrow);
        r.searchForAndJoinBurrow(w, 1);
        assertNull(r.getBurrow());
        r.searchForAndJoinBurrow(w, 2);
        assertNotNull(r.getBurrow());
        assertTrue(burrow.isDenizen(r));
    }

    @Test
    void reproduceIfPossible() {
        Burrow burrow = new Burrow(1, 3, new Location(0, 1));
        w.add(burrow);
        w.setTile(new Location(0, 1), burrow);
        Rabbit r2 = new Rabbit(1, 1, 1, null, false, burrow);
        w.add(r2);
        w.setTile(new Location(1, 0), r2);
        r.searchForAndJoinBurrow(w, 1);
        r.reproduceIfPossible(w);
        assertEquals(0, burrow.animalAmount());
        r.enterBurrow(w);
        r.reproduceIfPossible(w);
        assertEquals(1, burrow.animalAmount());
        r2.enterBurrow(w);
        r.reproduceIfPossible(w);
        assertEquals(2, burrow.animalAmount());
        r2.ageUp();
        r.reproduceIfPossible(w);
        assertEquals(3, burrow.animalAmount());
    }

    @Test
    void findAndEatFood() {
        assertFalse(r.findAndEatFood(w, w.getSurroundingTiles(r.getLocation(w))));
        assertFalse(r.getHasEaten());
        Grass grass = new Grass(2, new Location(1, 0));
        w.add(grass);
        w.setTile(new Location(1, 0), grass);
        assertTrue(r.findAndEatFood(w, w.getSurroundingTiles(r.getLocation(w))));
        assertTrue(r.getHasEaten());
    }
}