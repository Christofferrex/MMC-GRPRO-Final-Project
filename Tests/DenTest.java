import animals.Rabbit;
import animals.Wolf;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import structures.dens.Burrow;
import structures.dens.WolfDen;

import static org.junit.jupiter.api.Assertions.*;

class DenTest {
    World w;
    WolfDen wd;
    Burrow b;

    @BeforeEach
    void setUp() {
        w = new World(5);
        wd = new WolfDen(5, 5, new Location(2, 2));
        b = new Burrow(5, 5, new Location(3, 3));

        w.add(wd);
        w.add(b);

        w.setTile(new Location(2, 2), wd);
        w.setTile(new Location(3, 3), b);
    }

    @AfterEach
    void tearDown() {
        w = null;
        wd = null;
        b = null;
    }

    @Test
    void animalInDen() {
        //structures.dens.Burrow------------------------------------------------
        Rabbit r1 = new Rabbit(1, 1, 0, null, false, b);
        Rabbit r2 = new Rabbit(1, 1, 0, null, false, b);

        b.animalEntering(r1);
        assertTrue(b.animalInDen(r1));
        assertFalse(b.animalInDen(r2));

        //structures.dens.WolfDen------------------------------------------------
        Wolf w1 = new Wolf(1, 1, 0, null, false, wd);
        Wolf w2 = new Wolf(1, 1, 0, null, false, wd);

        wd.animalEntering(w1);
        assertTrue(wd.animalInDen(w1));
        assertFalse(wd.animalInDen(w2));
    }

    @Test
    void isFull() {
        //structures.dens.Burrow------------------------------------------------
        for (int i = 0; i < 4; i++) {
            b.animalEntering(new Rabbit(1, 1, 0, null, false, b));
        }
        assertFalse(b.isFull());

        b.animalEntering(new Rabbit(1, 1, 0, null, false, b));
        assertTrue(b.isFull());

        //structures.dens.WolfDen------------------------------------------------
        for (int i = 0; i < 4; i++) {
            wd.animalEntering(new Wolf(1, 1, 0, null, false, wd));
        }
        assertFalse(wd.isFull());

        wd.animalEntering(new Wolf(1, 1, 0,null, false, wd));
        assertTrue(wd.isFull());
    }

    @Test
    void atFullCapacity() {
        //structures.dens.Burrow------------------------------------------------
        for (int i = 0; i < 4; i++) {
            b.addDenizen(new Rabbit(1, 1, 0, null, false, b));
        }
        assertFalse(b.atFullCapacity());

        b.addDenizen(new Rabbit(1, 1, 0, null,false, b));
        assertTrue(b.atFullCapacity());

        //structures.dens.WolfDen------------------------------------------------
        for (int i = 0; i < 4; i++) {
            wd.addDenizen(new Wolf(1, 1, 0, null, false, wd));
        }
        assertFalse(wd.atFullCapacity());

        wd.addDenizen(new Wolf(1, 1, 0, null,false, wd));
        assertTrue(wd.atFullCapacity());
    }

    @Test
    void reproductionAvailable() {
        //structures.dens.Burrow------------------------------------------------
        b.animalEntering(new Rabbit(1, 1, 2, null,false, b));
        assertFalse(b.reproductionAvailable());

        b.animalEntering(new Rabbit(1, 1, 2, null,false, b));
        assertTrue(b.reproductionAvailable());
        assertFalse(b.reproductionAvailable());

        b.animalEntering(new Rabbit(1, 1, 0, null,false, b));
        b.animalEntering(new Rabbit(1, 1, 0, null,false, b));
        assertFalse(b.reproductionAvailable());

        b = new Burrow(5, 5, new Location(3, 3));
        for (int i = 0; i < 5; i++ ) {
            Rabbit rabbit = new Rabbit(1, 1, 2, null,false, b);
            b.animalEntering(rabbit);
            b.addDenizen(rabbit);
        }
        assertTrue(b.reproductionAvailable());

        //structures.dens.WolfDen------------------------------------------------
        wd.animalEntering(new Wolf(1, 1, 2, null,false, wd));
        assertFalse(wd.reproductionAvailable());

        wd.animalEntering(new Wolf(1, 1, 2, null,false, wd));
        assertTrue(wd.reproductionAvailable());
        assertFalse(wd.reproductionAvailable());

        wd.animalEntering(new Wolf(1, 1, 0, null,false, wd));
        wd.animalEntering(new Wolf(1, 1, 0, null,false, wd));
        assertFalse(wd.reproductionAvailable());

        wd = new WolfDen(5, 5, new Location(2, 2));
        for (int i = 0; i < 5; i++ ) {
            Wolf wolf = new Wolf(1, 1, 2, null,false, wd);
            wd.animalEntering(wolf);
            wd.addDenizen(wolf);
        }
        assertFalse(wd.reproductionAvailable());
    }

    @Test
    void animalAmount() {
        //structures.dens.Burrow------------------------------------------------
        assertEquals(0, b.animalAmount());

        b.animalEntering(new Rabbit(1, 1, 0, null,false, b));
        assertEquals(1, b.animalAmount());

        for (int i = 0; i < 4; i++) {
            b.animalEntering(new Rabbit(1, 1, 0, null,false, b));
        }
        assertTrue(b.isFull());
        assertEquals(5, b.animalAmount());

        //structures.dens.WolfDen------------------------------------------------
        assertEquals(0, wd.animalAmount());

        wd.animalEntering(new Wolf(1, 1, 0, null,false, wd));
        assertEquals(1, wd.animalAmount());

        for (int i = 0; i < 4; i++) {
            wd.animalEntering(new Wolf(1, 1, 0, null,false, wd));
        }
        assertTrue(wd.isFull());
        assertEquals(5, wd.animalAmount());
    }

    @Test
    void isNonBlocking() {
        //structures.dens.Burrow------------------------------------------------
        assertInstanceOf(NonBlocking.class, b);
        Rabbit rabbit = new Rabbit(1, 1, 0, null,false, b);
        w.add(rabbit);
        w.setTile(b.denLocation(), rabbit);
        assertEquals(b, w.getNonBlocking(b.denLocation()));
        assertEquals(rabbit, w.getTile(b.denLocation()));

        //structures.dens.WolfDen------------------------------------------------
        assertInstanceOf(NonBlocking.class, wd);
        Wolf wolf = new Wolf(1, 1, 0, null,false, wd);
        w.add(wolf);
        w.setTile(wd.denLocation(), wolf);
        assertEquals(wd, w.getNonBlocking(wd.denLocation()));
        assertEquals(wolf, w.getTile(wd.denLocation()));
    }
}