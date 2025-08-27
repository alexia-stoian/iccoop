package ch.epfl.cs107.icoop.area;

import ch.epfl.cs107.icoop.actor.*;
import ch.epfl.cs107.play.engine.actor.Background;
import ch.epfl.cs107.play.engine.actor.Foreground;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.signal.logic.Logic;


public class Spawn extends ICoopArea {
    private static Logic signalSpawn = Logic.FALSE;

    ///Setter for the signal
    public static void setSignalSpawn(Logic signal) {
        signalSpawn = signal;
    }

    ///Creates the area as shown in the game
    @Override
    protected void createArea() {
        registerActor(new Background(this));
        registerActor(new Foreground(this));

        DiscreteCoordinates blueArrival = new DiscreteCoordinates(1, 12);
        DiscreteCoordinates redArrival = new DiscreteCoordinates(1, 5);
        DiscreteCoordinates mainCell = new DiscreteCoordinates(19, 15);
        DiscreteCoordinates otherCoord = new DiscreteCoordinates(19, 16);
        DiscreteCoordinates[] coords = {blueArrival, redArrival};

        registerActor(new Door("OrbWay", coords, Logic.TRUE, this, mainCell, otherCoord));
        registerActor(new Rock(this, Orientation.DOWN, new DiscreteCoordinates(10, 10), "rock.1"));
        registerActor(new Explosive(this, Orientation.DOWN, new DiscreteCoordinates(11, 10), "icoop/explosive"));
        registerActor(new ElementalWall(this, Orientation.LEFT, new DiscreteCoordinates(8, 9), Logic.TRUE, "fire"));

        blueArrival = new DiscreteCoordinates(2, 39);
        redArrival = new DiscreteCoordinates(3, 39);
        mainCell = new DiscreteCoordinates(4, 0);
        otherCoord = new DiscreteCoordinates(5, 0);
        DiscreteCoordinates[] coords1 = {blueArrival, redArrival};

        registerActor(new Door("Maze", coords1, Logic.TRUE, this, mainCell, otherCoord));
        blueArrival = new DiscreteCoordinates(13, 6);
        redArrival = new DiscreteCoordinates(14, 6);
        mainCell = new DiscreteCoordinates(6, 11);
        coords = new DiscreteCoordinates[]{blueArrival, redArrival};
        registerActor(new ManorDoor("Spawn", coords, Logic.FALSE, this, mainCell));


        registerActor(new Grass(this, Orientation.DOWN, new DiscreteCoordinates(4, 0)));
        registerActor(new Grass(this, Orientation.DOWN, new DiscreteCoordinates(5, 0)));
        registerActor(new Grass(this, Orientation.DOWN, new DiscreteCoordinates(19, 16)));
        registerActor(new Grass(this, Orientation.DOWN, new DiscreteCoordinates(19, 15)));
        for (int i = 10; i <= 16; i++) {
            for (int j = 3; j <= 7; j++) {
                registerActor(new Grass(this, Orientation.DOWN, new DiscreteCoordinates(i, j)));
            }
        }
    }

    /**
     * Getter for the title of the area
     *
     * @return (String)
     */
    @Override
    public String getTitle() {
        return "Spawn";
    }

    /**
     * Getter for the signal
     *
     * @return (boolean): true if the signal is TRUE, false otherwise
     */
    public boolean isOn() {
        return signalSpawn == Logic.TRUE;
    }

}
