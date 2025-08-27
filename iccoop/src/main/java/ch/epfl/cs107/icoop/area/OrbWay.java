package ch.epfl.cs107.icoop.area;

import ch.epfl.cs107.icoop.actor.*;
import ch.epfl.cs107.play.engine.actor.Background;
import ch.epfl.cs107.play.engine.actor.Foreground;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.signal.logic.Logic;

public final class OrbWay extends ICoopArea {

    private static Logic signalOrbway = Logic.FALSE;

    /**
     * Getter for the signal of the area
     *
     * @return (Logic)
     */
    public static Logic getSignalOrbway() {
        return signalOrbway;
    }

    ///Setter for the signal
    public static void setSignalOrbway(Logic signal) {
        signalOrbway = signal;
    }

    ///Creates the area as shown in the game
    @Override
    protected void createArea() {
        registerActor(new Background(this));
        registerActor(new Foreground(this));

        DiscreteCoordinates blueArrival = new DiscreteCoordinates(18, 16);
        DiscreteCoordinates redArrival = new DiscreteCoordinates(18, 15);
        DiscreteCoordinates mainCell = new DiscreteCoordinates(0, 14);
        DiscreteCoordinates[] coords = {blueArrival, redArrival};

        DiscreteCoordinates coord1 = new DiscreteCoordinates(0, 13);
        DiscreteCoordinates coord2 = new DiscreteCoordinates(0, 12);
        DiscreteCoordinates coord3 = new DiscreteCoordinates(0, 11);
        DiscreteCoordinates coord4 = new DiscreteCoordinates(0, 10);

        registerActor(new Door("Spawn", coords, Logic.TRUE, this, mainCell, coord1, coord2, coord3, coord4));
        registerActor(new Orb(this, Orientation.UP, new DiscreteCoordinates(17, 12), "fire"));
        registerActor(new Orb(this, Orientation.UP, new DiscreteCoordinates(17, 6), "water"));

        mainCell = new DiscreteCoordinates(0, 8);
        coord1 = new DiscreteCoordinates(0, 7);
        coord2 = new DiscreteCoordinates(0, 6);
        coord3 = new DiscreteCoordinates(0, 5);
        coord4 = new DiscreteCoordinates(0, 4);
        registerActor(new Door("Spawn", coords, Logic.TRUE, this, mainCell, coord1, coord2, coord3, coord4));

        PressurePlate plate1 = new PressurePlate(this, Orientation.DOWN, new DiscreteCoordinates(5, 7), Logic.FALSE);
        registerActor(plate1);
        PressurePlate plate2 = new PressurePlate(this, Orientation.DOWN, new DiscreteCoordinates(5, 10), Logic.FALSE);
        registerActor(plate2);

        for (int i = 0; i <= 4; i++) {
            registerActor(new ElementalWall(this, Orientation.LEFT, new DiscreteCoordinates(12, 10 + i), plate1, "fire"));
            registerActor(new ElementalWall(this, Orientation.LEFT, new DiscreteCoordinates(12, 4 + i), plate2, "water"));
        }


        registerActor(new ElementalWall(this, Orientation.LEFT, new DiscreteCoordinates(7, 12), Logic.FALSE, "water"));
        registerActor(new ElementalWall(this, Orientation.LEFT, new DiscreteCoordinates(7, 6), Logic.FALSE, "fire"));

        registerActor(new Heart(this, Orientation.DOWN, new DiscreteCoordinates(8, 4)));
        registerActor(new Heart(this, Orientation.DOWN, new DiscreteCoordinates(10, 6)));
        registerActor(new Heart(this, Orientation.DOWN, new DiscreteCoordinates(5, 13)));
        registerActor(new Heart(this, Orientation.DOWN, new DiscreteCoordinates(10, 11)));

    }

    /**
     * Getter for the title of the area
     *
     * @return (String)
     */
    @Override
    public String getTitle() {
        return "OrbWay";
    }

    /**
     * Getter for the signal
     *
     * @return (boolean): true if the signal is TRUE, false otherwise
     */
    public boolean isOn() {
        return signalOrbway == Logic.TRUE;
    }

}
