import animals.Bear;
import animals.Rabbit;
import animals.Wolf;
import fungi.Cordyceps;
import fungi.Fungi;
import itumulator.world.Location;
import itumulator.world.World;
import structures.dens.Burrow;
import structures.food.BerryBush;
import structures.food.Carcass;
import structures.food.Grass;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

/**
 * A class meant to read text input files given for the assignment and create the correct objects in the requested amount while adding them to the world, so the simulation can begin.
 */
public class InputHandler {
    private final int worldSize;
    private final Scanner scanner;
    private final Random r;

    /**
     * A constructor that instantiates the {@link InputHandler} object by creating a new {@link Random} object and a new {@link Scanner} object which accepts the {@link File} given to the {@link InputHandler}. It also immediately reads and saves the size of the {@link World} from the inputfile.
     * @param file The file that should be read by the {@link InputHandler}.
     */
    public InputHandler(File file) {
        r = new Random();

        try {
            scanner = new Scanner(file);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }

        this.worldSize = scanner.nextInt();
        scanner.nextLine();
    }

    /**
     * Reads the rest of the inputfile line by line and creates as well as places every object specified by the file in the given {@link World} object.
     * @param w The {@link World} object that all the objects in the input file should be spawned in.
     */
    public void spawnObjects(World w) {
        while(scanner.hasNextLine()) {
            String[] keyValuePair = scanner.nextLine().toLowerCase().split(" ");

            boolean makeFungi = false;
            boolean makeCordyceps = false;
            int typeIndex = 0;
            int amountIndex = 1;
            int territoryIndex = 2;

            if (Objects.equals(keyValuePair[1], "fungi")) {
                makeFungi = true;
                amountIndex = 2;
                territoryIndex = 3;
            }
            else if (Objects.equals(keyValuePair[0], "cordyceps")) {
                makeCordyceps = true;
                typeIndex = 1;
                amountIndex = 2;
                territoryIndex = 3;
            }

            String[] spawnInterval = keyValuePair[amountIndex].split("-");
            Location territoryCenter = null;
            int loopAmount;

            if (keyValuePair.length - 1 == territoryIndex && Objects.equals(keyValuePair[territoryIndex].substring(0, 1), "(")) {
                String[] coordinates = keyValuePair[territoryIndex].split(",");
                int x = Integer.parseInt(coordinates[0].substring(1));
                int y = Integer.parseInt(coordinates[1].substring(0, coordinates[1].length() - 1));
                territoryCenter = new Location(x, y);
            }

            if (spawnInterval.length > 1) {
                loopAmount = r.nextInt(Integer.parseInt(spawnInterval[0]), Integer.parseInt(spawnInterval[1]) + 1);
            }
            else {
                loopAmount = Integer.parseInt(keyValuePair[amountIndex]);
            }

            List<Wolf> cachedWolfPack = new ArrayList<>();
            for (int i = 0; i < loopAmount; i++) {
                Object spawnedObject;

                Location location = getRandomEmptyLocation(w);
                if (location == null) throw new RuntimeException("Spawn Location null");

                Fungi fungi = makeFungi ? new Fungi(location, 4, w) : null;
                Cordyceps cordyceps = makeCordyceps ? new Cordyceps(location, 4, w) : null;

                spawnedObject = switch (keyValuePair[typeIndex]) {
                    case "grass" -> new Grass(r.nextInt(Grass.getMinHealth(), Grass.getMaxHealth()), location);
                    case "rabbit" -> new Rabbit(5, 3, 2, cordyceps, false, null);
                    case "burrow" -> new Burrow(3, 5, location);
                    case "berrybush", "berry" -> new BerryBush(1);
                    case "carcass" -> new Carcass(3,false, fungi);
                    case "largecarcass" -> new Carcass(6, true, fungi);
                    case "bear" -> new Bear(3, 10, 3, cordyceps, territoryCenter == null ? location : territoryCenter);
                    case "wolf" -> new Wolf(3, 5, 2, cordyceps, false, null);
                    default -> null;
                };

                if (fungi != null) fungi.setHost(spawnedObject);
                if (cordyceps != null) cordyceps.setHost(spawnedObject);
                if (spawnedObject instanceof Wolf) cachedWolfPack.add((Wolf)spawnedObject);

                w.setTile(territoryCenter == null ? location : territoryCenter, spawnedObject);
            }

            for (Wolf wolf : cachedWolfPack) {
                wolf.setPack(cachedWolfPack);
            }
        }
    }

    /**
     * Finds and returns an empty {@link Location} in the given {@link World} that a new object can be spawned on. If the method fails to do this 200 consecutive times, it gives up and returns {@code null}.
     * @param w The {@link World} object that all the objects in the input file should be spawned in.
     * @return A new {@link Location} object representing the empty location or {@code null} if it's unable to find one 200 times consecutively.
     */
    public Location getRandomEmptyLocation(World w) {
        Location location = new Location(-1, -1);
        int attempts = 0;
        while (location.getX() == -1) {
            Location randomLocation = new Location(r.nextInt(0, worldSize), r.nextInt(0, worldSize));
            if (!w.containsNonBlocking(randomLocation) && w.isTileEmpty(randomLocation)) {
                location = randomLocation;
            }

            attempts++;
            if (attempts > 200) return null;
        }
        return location;
    }

    /**
     * Returns the intended size of the simulation's {@link World}, which was read from the given inputfile.
     * @return The int representing the desired size of the simulation's {@link World}
     */
    public int getWorldSize() {
        return worldSize;
    }
}
