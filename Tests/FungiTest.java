import animals.Rabbit;
import fungi.Fungi;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import structures.food.Carcass;
import structures.food.Grass;

import static org.junit.jupiter.api.Assertions.*;

class FungiTest {
    World w;
    Rabbit r;
    Carcass c;
    Carcass c2;
    Fungi f;
    Location lf;
    Location lc;
    Location lc2;

    @BeforeEach
    void setUp() {
        w = new World(15);
        lf = new Location(0,0);
        lc = new Location(2,2);
        lc2 = new Location(4,4);
        r = new Rabbit(3,3,0,null,false,null);
        c = new Carcass(3,false,null);
        f = new Fungi(lf,4,w);
        c2 = new Carcass(3,false,f);
        w.add(c);
        w.setTile(lc,c);
        w.add(c2);
        w.setTile(lc2,c2);
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    void setHost() {
        f.setHost(r);
        assertNotNull(f.getHost());
    }

    @Test
    void takeDamage() {
        f.damageStructure(1, w);
        assertEquals(3,f.getHealth());
    }

    @Test
    void death() {
        f.setHost(r);
        f.death(w);
        assertInstanceOf(Grass.class, w.getTile(lf));
        assertNull(f.getHost());
        assertNull(f.getLocation());
    }

    @Test
    void consumeHost() {
        f.setHost(r);
        f.consumeHost(w);
        assertEquals(2,r.getHealth());
        assertEquals(5,f.getHealth());
        f.setHost(c);
        f.consumeHost(w);
        assertEquals(2,c.getHealth());
        assertEquals(6,f.getHealth());
    }

    @Test
    void spread() {
        assertTrue(c2.hasFungi());
        assertFalse(c.hasFungi());
        f.spread(w);
        assertTrue(c2.hasFungi());
        assertTrue(c.hasFungi());
    }

    @Test
    void onHostDeath() {
        f.setHost(r);
        f.onHostDeath(w);
        assertNull(f.getHost());
        assertTrue(w.isOnTile(f));
    }
}