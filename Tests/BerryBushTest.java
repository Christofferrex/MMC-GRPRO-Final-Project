import itumulator.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
    }

    @Test
    void act() {
        for (int i = 0; i < 1000; i++) {
            bb.act(w);
        }
        assertTrue(bb.isBerriesAvailable());
    }
}