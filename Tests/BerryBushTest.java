import itumulator.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import structures.food.BerryBush;

import static org.junit.jupiter.api.Assertions.*;

class BerryBushTest {
    World w;
    BerryBush bb;

    @BeforeEach
    void setUp() {
        w = new World(5);
        bb = new BerryBush(1);
    }

    @AfterEach
    void tearDown() {
        w = null;
        bb = null;
    }

    @Test
    void makeBerriesAvailable() {
        assertFalse(bb.isBerriesAvailable());
        bb.makeBerriesAvailable();
        assertTrue(bb.isBerriesAvailable());
    }
}