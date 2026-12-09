import animals.Rabbit;
import animals.Wolf;
import itumulator.world.Location;
import itumulator.world.NonBlocking;
import itumulator.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import structures.food.Grass;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GrassTest {
    World w;
    Grass g;

    @BeforeEach
    void setUp() {
        w = new World(3);
        g = new Grass(1, new Location(1, 1));
        w.add(g);
        w.setTile(new Location(1, 1), g);
    }

    @AfterEach
    void tearDown() {
        w = null;
        g = null;
    }

    @Test
    void growGrass() {
        g.growGrass(w);
        Set<Location> surroundingTiles = w.getSurroundingTiles(new Location(1,1));
        int grassFound = 0;
        for (Location location : surroundingTiles) {
            if (w.getTile(location) != null) {
                assertInstanceOf(Grass.class, w.getTile(location));
                grassFound++;
            }
        }
        assertEquals(1, grassFound);
    }

    @Test
    void isNonBlocking() {
        assertInstanceOf(NonBlocking.class, g);
        Rabbit rabbit = new Rabbit(1, 1, 0, null,false, null);
        Location grassLocation = new Location(1, 1);
        w.add(rabbit);
        w.setTile(grassLocation, rabbit);
        assertEquals(g, w.getNonBlocking(grassLocation));
        assertEquals(rabbit, w.getTile(grassLocation));
    }
}