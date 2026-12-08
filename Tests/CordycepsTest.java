import animals.Rabbit;
import fungi.Cordyceps;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CordycepsTest {
    World w;
    Rabbit r;
    Rabbit r2;
    Cordyceps c;
    Location lc;
    Location lr;
    Location lr2;

    @BeforeEach
    void setUp() {
        w = new World(15);
        lc = new Location(0,0);
        c = new Cordyceps(lc,4,w);
        r = new Rabbit(3,3,0,null,false,null);
        r2 = new Rabbit(3,3,0,c,false,null);
        lr = new Location(2,2);
        lr2 = new Location(4,4);
        w.add(r);
        w.setTile(lr,r);
        w.add(r2);
        w.setTile(lr2,r2);
    }

    @AfterEach
    void tearDown() {
    }

    //test for cordyceps being able
    @Test
    void spread() {
        assertTrue(r2.hasCordyceps());
        assertFalse(r.hasCordyceps());
        c.spread(w);
        assertTrue(r2.hasCordyceps());
        assertFalse(r.hasCordyceps());
        w.move(r,new Location(lr.getX()-1,lr.getY()-1));
        c.spread(w);
        assertTrue(r2.hasCordyceps());
        assertTrue(r.hasCordyceps());
    }
}