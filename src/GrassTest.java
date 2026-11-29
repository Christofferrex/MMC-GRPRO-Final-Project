import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
    void act() {
        for (int i = 0; i < 1000; i++) {
            g.act(w);
        }
        Set<Location> surroundingTiles = w.getSurroundingTiles(new Location(1,1));
        for (Location location : surroundingTiles) {
            if (w.getTile(location) != null) {
                assertInstanceOf(Grass.class, w.getTile(location));
            }
        }
    }
}