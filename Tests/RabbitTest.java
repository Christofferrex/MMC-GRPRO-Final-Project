import animals.Rabbit;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RabbitTest {
    World w;
    Rabbit r;

    @BeforeEach
    void setUp() {
        w = new World(5);
        r = new Rabbit(3,3,0,null,false,null);
        Location l = new Location(0,0);
        w.add(r);
        w.setTile(l,r);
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
}