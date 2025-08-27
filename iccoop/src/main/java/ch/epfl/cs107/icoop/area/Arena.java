package ch.epfl.cs107.icoop.area;

import ch.epfl.cs107.icoop.ICoopBehavior;
import ch.epfl.cs107.icoop.actor.Key;
import ch.epfl.cs107.icoop.actor.Rock;
import ch.epfl.cs107.icoop.actor.Teleporter;
import ch.epfl.cs107.play.engine.actor.Background;
import ch.epfl.cs107.play.engine.actor.Foreground;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.signal.logic.Logic;


public class Arena extends ICoopArea {

    private static Logic signalArena = Logic.FALSE;

    /**
     * Getter for the signal of the area
     *
     * @return (Logic)
     */
    public static Logic getSignalArena() {
        return signalArena;
    }

    ///Setter for the signal
    public static void setSignalArena(Logic signal) {
        signalArena = signal;
    }

    ///Creates the area as shown in the game
    @Override
    protected void createArea() {
        registerActor(new Background(this));
        registerActor(new Foreground(this));

        for (int y = 0; y < getHeight(); y++) {
            for (int x = 0; x < getWidth(); x++) {
                if (this.getBehavior().getThisCell(x, y).getType() == ICoopBehavior.ICoopCellType.ROCK) {
                    registerActor(new Rock(this, Orientation.DOWN, new DiscreteCoordinates(x, y), "rock.1"));
                } else if (this.getBehavior().getThisCell(x, y).getType() == ICoopBehavior.ICoopCellType.OBSTACLE) {
                    registerActor(new Rock(this, Orientation.DOWN, new DiscreteCoordinates(x, y), "rock.2"));
                }
            }
        }


        Key blueKey = new Key(this, Orientation.RIGHT, new DiscreteCoordinates(9, 4), "water", Logic.FALSE);
        registerActor(blueKey);
        Key redKey = new Key(this, Orientation.RIGHT, new DiscreteCoordinates(9, 16), "fire", Logic.FALSE);
        registerActor(redKey);
        DiscreteCoordinates blueArrival = new DiscreteCoordinates(6, 7);
        DiscreteCoordinates redArrival = new DiscreteCoordinates(7, 7);
        DiscreteCoordinates mainCell = new DiscreteCoordinates(10, 11);
        DiscreteCoordinates[] coords = {blueArrival, redArrival};

        registerActor(new Teleporter("Spawn", coords, Logic.FALSE, this, mainCell, blueKey, redKey));
    }

    /**
     * Getter for the title of the area
     *
     * @return (String)
     */
    @Override
    public String getTitle() {
        return "Arena";
    }

    /**
     * Getter for the signal
     *
     * @return (boolean): true if the signal is TRUE, false otherwise
     */
    public boolean isOn() {
        return signalArena == Logic.TRUE;
    }
}
