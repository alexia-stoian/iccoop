package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.signal.logic.Logic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

///Door is used to switch between areas, it is invisible.
///It is activated by stepping on it
public class Door extends AreaEntity {
    private final String areaName;
    private final List<DiscreteCoordinates> enterCoordinates;
    private final Logic signal;
    private final List<DiscreteCoordinates> currCoordinates;

    /**
     * Default Door constructor
     *
     * @param areaName         (String): Name of new area. Not null
     * @param enterCoordinates (DiscreteCoordinates): Initial coordinates of the player in the new ICoopArea. Not null
     * @param signal           (Logic): Signal is true if the door is active
     * @param belongArea       (Area): The owner area of the door. Not null
     * @param mainCell:        (DiscreteCoordinates):The coordinates in the owner area. Not null
     * @param othCoordinates   (DiscreteCoordinates): Other coordinates for the door in the owner area. Can be null
     */
    public Door(String areaName, DiscreteCoordinates[] enterCoordinates, Logic signal,
                Area belongArea, DiscreteCoordinates mainCell, DiscreteCoordinates... othCoordinates) {
        super(belongArea, Orientation.LEFT, mainCell);
        this.areaName = areaName;
        this.enterCoordinates = Arrays.asList(enterCoordinates);
        this.signal = signal;
        currCoordinates = new ArrayList<>();
        currCoordinates.add(mainCell);
        currCoordinates.addAll(Arrays.asList(othCoordinates));
    }

    /**
     * Default Door constructor
     *
     * @param areaName         (String): Name of new area. Not null
     * @param enterCoordinates (DiscreteCoordinates): Initial coordinates of the player in the new ICoopArea. Not null
     * @param signal           (Logic): Signal is true if the door is active
     * @param belongArea       (Area): The owner area of the door. Not null
     * @param mainCell:        (DiscreteCoordinates):The coordinates in the owner area. Not null
     * @param othCoordinates   (DiscreteCoordinates): Other coordinates for the door in the owner area. Not null
     */
    public Door(String areaName, DiscreteCoordinates[] enterCoordinates, Logic signal,
                Area belongArea, DiscreteCoordinates mainCell, DiscreteCoordinates othCoordinates) {
        super(belongArea, Orientation.LEFT, mainCell);
        this.areaName = areaName;
        this.enterCoordinates = Arrays.asList(enterCoordinates);
        this.signal = signal;
        currCoordinates = new ArrayList<>();
        currCoordinates.add(mainCell);
        currCoordinates.add(othCoordinates);
    }

    /**
     * Getter for the current cells
     *
     * @return (List < DiscreteCoordinates >): current coordinates
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return currCoordinates;
    }

    @Override
    public boolean takeCellSpace() {
        return false;
    }

    @Override
    public boolean isCellInteractable() {
        return true;
    }

    @Override
    public boolean isViewInteractable() {
        return false;
    }


    ///Doors can accept interactions
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

    /**
     * Getter for the signal
     *
     * @return (boolean): true is the signal is TRUE, false otherwise
     */
    public boolean isOn() {
        return signal.isOn();
    }

    /**
     * Getter for the destination area name
     *
     * @return (String): the name of the destination area
     */
    public String getDestinationArea() {
        return areaName;
    }

    /**
     * Getter for the enter destination
     *
     * @return (List < DiscreteCoordinates >): the enter destination
     */
    public List<DiscreteCoordinates> getPlayerEnterDestination() {
        return enterCoordinates;
    }
}
