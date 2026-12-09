import abstractObjects.Animal;
import animals.Bear;
import animals.Rabbit;
import animals.Wolf;
import fungi.Cordyceps;
import fungi.Fungi;
import itumulator.world.Location;
import itumulator.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import structures.dens.Burrow;
import structures.food.BerryBush;
import structures.food.Carcass;
import structures.food.Grass;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class InputHandlerTest {
    private InputHandler ih;
    private World w;
    private File file;

    @BeforeEach
    void setUp() {
        try {
            file = new File("resources/data/inputHandlerTest.txt");
            file.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @AfterEach
    void tearDown() {
        ih = null;
        w = null;
    }

    private void writeToFile(String string) {
        try {
            PrintWriter writer = new PrintWriter("resources/data/inputHandlerTest.txt");
            writer.println(string);
            writer.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    private void createWorld() {
        ih = new InputHandler(file);
        w = new World(ih.getWorldSize());
        ih.spawnObjects(w);
    }

    @Test
    void doesSpawnGrass() {
        writeToFile("15\nGrass 3\ngrass 1-2");
        createWorld();

        for (Object entity : w.getEntities().keySet()) {
            assertInstanceOf(Grass.class, entity);
        }
    }

    @Test
    void doesSpawnRabbit() {
        writeToFile("15\nRabbit 3\nrabbit 1-2");
        createWorld();

        for (Object entity : w.getEntities().keySet()) {
            assertInstanceOf(Rabbit.class, entity);
        }
    }

    @Test
    void doesSpawnBurrow() {
        writeToFile("15\nBurrow 3\nburrow 1-2");
        createWorld();

        for (Object entity : w.getEntities().keySet()) {
            assertInstanceOf(Burrow.class, entity);
        }
    }

    @Test
    void doesSpawnWolf() {
        writeToFile("15\nWolf 3\nwolf 3");
        createWorld();

        for (Object entity : w.getEntities().keySet()) {
            assertInstanceOf(Wolf.class, entity);
            Wolf wolf = (Wolf)entity;
            assertEquals(3, wolf.packSize());
        }

        writeToFile("15\nwolf 1-2");
        createWorld();

        for (Object entity : w.getEntities().keySet()) {
            assertInstanceOf(Wolf.class, entity);
        }
    }

    @Test
    void doesSpawnBear() {
        writeToFile("15\nBear 1 (2,4)\nBear 3\nbear 1-2");
        createWorld();

        for (Object entity : w.getEntities().keySet()) {
            assertInstanceOf(Bear.class, entity);
        }
    }

    @Test
    void doesSpawnBerryBush() {
        writeToFile("15\nBerryBush 2\nBerry 3\nberrybush 1-2\nberry 1-2");
        createWorld();

        for (Object entity : w.getEntities().keySet()) {
            assertInstanceOf(BerryBush.class, entity);
        }
    }

    @Test
    void doesSpawnCarcass() {
        writeToFile("15\nCarcass 2\nLargeCarcass 3\ncarcass 1-2\nlargecarcass 1-2");
        createWorld();

        for (Object entity : w.getEntities().keySet()) {
            assertInstanceOf(Carcass.class, entity);
            Carcass carcass = (Carcass)entity;
            assertFalse(carcass.hasFungi());
        }
    }

    @Test
    void doesSpawnCarcassFungi() {
        writeToFile("15\nCarcass fungi 2\nLargeCarcass fungi 3\ncarcass fungi 1-2\nlargecarcass fungi 1-2");
        createWorld();

        for (Object entity : w.getEntities().keySet()) {
            if (entity instanceof Carcass carcass) {
                assertTrue(carcass.hasFungi());
            }
            else {
                assertInstanceOf(Fungi.class, entity);
            }
        }
    }

    @Test
    void doesSpawnCortyceps() {
        writeToFile("15\nCordyceps Rabbit 2\nCordyceps Wolf 3\nCordyceps Bear 1-2");
        createWorld();

        for (Object entity : w.getEntities().keySet()) {
            if (entity instanceof Animal animal) {
                assertTrue(animal.hasCordyceps());
            }
            else {
                assertInstanceOf(Cordyceps.class, entity);
            }
        }

        writeToFile("15\nRabbit 2\nWolf 3\nBear 1-2");
        createWorld();

        for (Object entity : w.getEntities().keySet()) {
            Animal animal = (Animal)entity;
            assertFalse(animal.hasCordyceps());
        }
    }

    @Test
    void getRandomEmptyLocation() {
        writeToFile("5");
        createWorld();

        ArrayList<Location> locations = new ArrayList<>();
        int worldSize = 5;

        for (int i = 0; i < worldSize; i++) {
            for (int j = 0; j < worldSize; j++) {
                Location location = ih.getRandomEmptyLocation(w);
                assertFalse(locations.contains(location));
                assertNotNull(location);
                assertNotEquals(-1, location.getX());
                assertNotEquals(-1, location.getY());
                locations.add(location);
                Object anyObject = new Object();
                w.add(anyObject);
                w.setTile(location, anyObject);
            }
        }
    }
}