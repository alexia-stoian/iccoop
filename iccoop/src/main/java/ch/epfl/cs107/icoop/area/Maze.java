package ch.epfl.cs107.icoop.area;

import ch.epfl.cs107.icoop.actor.*;
import ch.epfl.cs107.play.engine.actor.Background;
import ch.epfl.cs107.play.engine.actor.Foreground;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.signal.logic.Logic;

public class Maze extends ICoopArea {

    private static Logic signalMaze = Logic.FALSE;

    /**
     * Getter for the signal of the area
     *
     * @return (Logic)
     */
    public static Logic getSignalMaze() {
        return signalMaze;
    }

    ///Setter for the signal
    public static void setSignalMaze(Logic signal) {
        signalMaze = signal;
    }

    ///Creates the area as shown in the game
    @Override
    protected void createArea() {
        registerActor(new Background(this));
        registerActor(new Foreground(this));
        registerActor(new ElementalWall(this, Orientation.LEFT, new DiscreteCoordinates(4, 35), Logic.FALSE, "water"));
        registerActor(new ElementalWall(this, Orientation.LEFT, new DiscreteCoordinates(4, 36), Logic.FALSE, "water"));

        PressurePlate plate1 = new PressurePlate(this, Orientation.DOWN, new DiscreteCoordinates(6, 33), Logic.FALSE);
        registerActor(plate1);
        registerActor(new ElementalWall(this, Orientation.LEFT, new DiscreteCoordinates(6, 35), plate1, "fire"));
        registerActor(new ElementalWall(this, Orientation.LEFT, new DiscreteCoordinates(6, 36), plate1, "fire"));

        registerActor(new ElementalWall(this, Orientation.DOWN, new DiscreteCoordinates(2, 34), Logic.FALSE, "fire"));
        registerActor(new ElementalWall(this, Orientation.DOWN, new DiscreteCoordinates(3, 34), Logic.FALSE, "fire"));

        registerActor(new Explosive(this, Orientation.DOWN, new DiscreteCoordinates(6, 25), "icoop/explosive"));

        registerActor(new ElementalWall(this, Orientation.DOWN, new DiscreteCoordinates(5, 24), Logic.FALSE, "water"));
        registerActor(new ElementalWall(this, Orientation.DOWN, new DiscreteCoordinates(6, 24), Logic.FALSE, "water"));

        Lever lever = new Lever(this, Orientation.DOWN, new DiscreteCoordinates(9, 25), Logic.FALSE);
        registerActor(lever);

        registerActor(new ElementalWall(this, Orientation.DOWN, new DiscreteCoordinates(8, 21), lever, "fire"));

        registerActor(new Heart(this, Orientation.DOWN, new DiscreteCoordinates(15, 18)));
        registerActor(new Heart(this, Orientation.DOWN, new DiscreteCoordinates(16, 19)));
        registerActor(new Heart(this, Orientation.DOWN, new DiscreteCoordinates(14, 19)));
        registerActor(new Heart(this, Orientation.DOWN, new DiscreteCoordinates(14, 17)));

        registerActor(new ElementalWall(this, Orientation.DOWN, new DiscreteCoordinates(8, 4), Logic.FALSE, "water"));

        registerActor(new ElementalWall(this, Orientation.DOWN, new DiscreteCoordinates(13, 4), Logic.FALSE, "fire"));

        registerActor(new HellSkull(this, Orientation.RIGHT, new DiscreteCoordinates(12, 33)));
        registerActor(new HellSkull(this, Orientation.RIGHT, new DiscreteCoordinates(12, 31)));
        registerActor(new HellSkull(this, Orientation.RIGHT, new DiscreteCoordinates(12, 29)));
        registerActor(new HellSkull(this, Orientation.RIGHT, new DiscreteCoordinates(12, 27)));
        registerActor(new HellSkull(this, Orientation.RIGHT, new DiscreteCoordinates(12, 25)));
        registerActor(new HellSkull(this, Orientation.RIGHT, new DiscreteCoordinates(10, 33)));
        registerActor(new HellSkull(this, Orientation.RIGHT, new DiscreteCoordinates(10, 32)));
        registerActor(new HellSkull(this, Orientation.RIGHT, new DiscreteCoordinates(10, 30)));
        registerActor(new HellSkull(this, Orientation.RIGHT, new DiscreteCoordinates(10, 28)));
        registerActor(new HellSkull(this, Orientation.RIGHT, new DiscreteCoordinates(10, 26)));

        registerActor(new Staff(this, Orientation.DOWN, new DiscreteCoordinates(13, 2), "fire"));
        registerActor(new Staff(this, Orientation.DOWN, new DiscreteCoordinates(8, 2), "water"));


        DiscreteCoordinates blueArrival = new DiscreteCoordinates(14, 15);
        DiscreteCoordinates redArrival = new DiscreteCoordinates(4, 5);
        DiscreteCoordinates mainCell = new DiscreteCoordinates(19, 6);
        DiscreteCoordinates otherCoord = new DiscreteCoordinates(19, 7);
        DiscreteCoordinates[] coords = {blueArrival, redArrival};

        registerActor(new Door("Arena", coords, Logic.TRUE, this, mainCell, otherCoord));

        registerActor(new BombFoe(this, Orientation.DOWN, new DiscreteCoordinates(5, 15), "icoop/bombFoe"));
        registerActor(new BombFoe(this, Orientation.DOWN, new DiscreteCoordinates(6, 17), "icoop/bombFoe"));
        registerActor(new BombFoe(this, Orientation.DOWN, new DiscreteCoordinates(10, 17), "icoop/bombFoe"));
        registerActor(new BombFoe(this, Orientation.DOWN, new DiscreteCoordinates(5, 14), "icoop/bombFoe"));

        registerActor(new Rock(this, Orientation.DOWN, new DiscreteCoordinates(18, 7), "rock.1"));
        registerActor(new Rock(this, Orientation.DOWN, new DiscreteCoordinates(18, 6), "rock.1"));


    }

    /**
     * Getter for the title of the area
     *
     * @return (String)
     */
    @Override
    public String getTitle() {
        return "Maze";
    }

    /**
     * Getter for the signal
     *
     * @return (boolean): true if the signal is TRUE, false otherwise
     */
    public boolean isOn() {
        return signalMaze == Logic.TRUE;
    }


}
