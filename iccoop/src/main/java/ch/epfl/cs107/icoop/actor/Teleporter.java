package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.RPGSprite;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.RegionOfInterest;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.window.Canvas;

public class Teleporter extends Door {
    ///Teleporters have specific sprites
    private final Sprite sprite;
    ///The signal of the first Logic (in this case, the blue key)
    private final Logic signalBlue;
    ///The signal of the second Logic (in this case, the red key)
    private final Logic signalRed;
    ///The signal of the teleporter
    private Logic signal;

    /**
     * Default Door constructor
     *
     * @param areaName         (String): Name of new area. Not null
     * @param enterCoordinates (DiscreteCoordinates): Initial coordinates of the player in the new ICoopArea. Not null
     * @param signal           (Logic): Signal is true if the teleporter is active
     * @param belongArea       (Area): The owner area of the door. Not null
     * @param mainCell:        (DiscreteCoordinates):The coordinates in the owner area. Not null
     * @param othCoordinates   (DiscreteCoordinates): Other coordinates for the door in the owner area. Can be null
     * @param signalRed        (Logic): Signal can be true or false
     * @param signalBlue       (Logic): Signal can be true or false
     */
    public Teleporter(String areaName, DiscreteCoordinates[] enterCoordinates, Logic signal, Area belongArea, DiscreteCoordinates mainCell, Logic signalBlue, Logic signalRed, DiscreteCoordinates... othCoordinates) {
        super(areaName, enterCoordinates, signal, belongArea, mainCell, othCoordinates);
        this.signal = signal;
        this.signalBlue = signalBlue;
        this.signalRed = signalRed;
        sprite = new RPGSprite("shadow", 1, 1, this, new RegionOfInterest(0, 0, 32, 32));
    }

    /**
     * Renders itself on specified canvas, if both of the keys' signals are true
     *
     * @param canvas target, not null
     */
    public void draw(Canvas canvas) {
        if (signalRed.isOn() && signalBlue.isOn()) {
            signal = Logic.TRUE;
            sprite.draw(canvas);
        }
    }

    /**
     * Getter for the signal of the teleporter
     *
     * @return (boolean): the state of the signal
     */
    public boolean isOn() {
        return signal.isOn();
    }

    ///Capable of accepting interactions
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

}
