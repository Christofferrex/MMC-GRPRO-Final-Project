import animals.Bear;
import animals.Rabbit;
import itumulator.world.World;
import itumulator.world.Location;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import structures.food.BerryBush;
import structures.food.Carcass;

class BearTest {

    Location center;
    World w;
    Bear b;
    BerryBush bb;
    Carcass c;
    Rabbit r;

    @BeforeEach
    void setUp() {
        center = new Location(5, 5);
        w = new World(15);
        b = new Bear(5, 10, 0, null, center);
        bb = new BerryBush(1);
        c = new Carcass(5, true, null);
        r = new Rabbit(5, 3, 2, null, false, null);
        w.add(b);
        w.setTile(center, b);
        w.add(bb);
        w.setTile(new Location(center.getX()-1, center.getY()-1), bb);
        bb.makeBerriesAvailable();
        w.add(c);
        w.setTile(new Location(center.getX()+1, center.getY()+1), c);
        w.add(r);
        w.setTile(new Location(center.getX()-1, center.getY()), r);

    }

    @AfterEach
    void tearDown() {
        center = null;
        w = null;
        b = null;
        bb = null;
        c = null;
        r = null;
    }

    @Test
    void findAndEatFood() {
        assertTrue(b.findAndEatFood(w, w.getSurroundingTiles(b.getLocation(w))));
        assertTrue(b.getHasEaten());
        assertEquals(4, c.getHealth());
        w.move(c, new Location(0, 0));
        b.resetHasEaten();
        assertTrue(b.findAndEatFood(w, w.getSurroundingTiles(b.getLocation(w))));
        assertTrue(b.getHasEaten());
        assertFalse(bb.isBerriesAvailable());
        w.move(bb, new Location(14,14));
        b.resetHasEaten();
        assertFalse(b.findAndEatFood(w, w.getSurroundingTiles(b.getLocation(w))));
        assertFalse(b.getHasEaten());
    }

    @Test
    void isHunting() {
        assertTrue(b.isHunting(w, b.territory(w)));
        w.move(r, new Location(14,14));
        assertFalse(b.isHunting(w, b.territory(w)));
    }

    @Test
    void hunt() {
        assertTrue(b.isHunting(w, b.territory(w)));
        b.hunt(w);
        assertEquals(1, r.getHealth());
    }

    @Test
    void randomMovement(){
        b.randomMovement(w);
        assertFalse(b.getLocation(w).getX() == center.getX() && b.getLocation(w).getY() == center.getY());
        w.move(b, new Location(14,14));
        b.randomMovement(w);
        assertTrue(b.getLocation(w).getX() == 14 && b.getLocation(w).getY() == 14);
    }
}