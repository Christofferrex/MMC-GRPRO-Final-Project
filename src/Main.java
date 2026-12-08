import java.awt.Color;
import java.io.File;

import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.World;
import structures.dens.Burrow;
import structures.dens.WolfDen;
import structures.food.BerryBush;
import structures.food.Grass;

public class Main {

    public static void main(String[] args) {
        InputHandler ih = new InputHandler(new File("resources/data/Tema3/tf3-3ab.txt"));

        Program p = new Program(ih.getWorldSize(), 800, 75);
        World w = p.getWorld();

        p.setDisplayInformation(Grass.class, new DisplayInformation(Color.green, "grass"));
        p.setDisplayInformation(Burrow.class, new DisplayInformation(Color.green, "rabbit-large"));
        p.setDisplayInformation(Burrow.class, new DisplayInformation(Color.green, "hole-small"));
        p.setDisplayInformation(WolfDen.class, new DisplayInformation(Color.green, "hole"));
        p.setDisplayInformation(BerryBush.class, new DisplayInformation(Color.green, "bush"));

        ih.spawnObjects(w);

        // w.setTile(new Location(0, 0), new <MyClass>());
        // p.setDisplayInformation(<MyClass>.class, new DisplayInformation(<Color>, "<ImageName>"));

//        structures.food.Grass Spawning:
//        w.setTile(new Location(0,0), new structures.food.Grass(r.nextInt(1, 3)));
//        p.setDisplayInformation(structures.food.Grass.class, new DisplayInformation(Color.green, "grass"));

        p.show();
    }
}