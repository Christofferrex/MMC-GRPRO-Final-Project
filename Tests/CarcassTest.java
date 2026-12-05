import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CarcassTest {
    World w;
    Carcass c;
    Location l;

    @BeforeEach
    void setUp() {
        w = new World(5);
        c = new Carcass(3,false, null);
        l = new Location(0,0);
        w.add(c);
        w.setTile(l,c);
        w.setCurrentLocation(l);
    }

    @AfterEach
    void tearDown() {
        w = null;
        c = null;
        l = null;
    }

    @Test
    void decompose() {
        c.decompose(w);
        assertFalse(w.contains(c));
        assertInstanceOf(Grass.class, w.getTile(l));
    }
}