package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

import java.util.List;

/// An Elemental item is a collectable that con only be colected by an ICoopPlayer of the same element
public class ElementalItem extends ICoopCollectable implements ElementalEntity {

    ///The element it serves
    private final String element;

    /**
     * Default CollectableAreaEntity constructor
     *
     * @param area        (Area): Owner area. Not null
     * @param position    (Coordinate): Initial position of the entity. Not null
     * @param orientation (Orientation): Initial orientation of the entity. Not null
     * @param element     (String): The element is serves. Not null
     */
    public ElementalItem(Area area, Orientation orientation, DiscreteCoordinates position, String element) {
        super(area, orientation, position);
        this.element = element;
    }

    /**
     * Getter for element
     *
     * @return (String)
     */
    @Override
    public String element() {
        return element;

    }

    /**
     * Getter for the current cells
     *
     * @return (List < DiscreteCoordinates >): current coordinates
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return List.of(this.getCurrentMainCellCoordinates());
    }

    @Override
    public boolean takeCellSpace() {
        return false;
    }

    @Override
    public boolean isCellInteractable() {
        return false;
    }

    @Override
    public boolean isViewInteractable() {
        return false;
    }


    ///Used for accepting interactions
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

}
