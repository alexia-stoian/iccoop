package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.RPGSprite;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.window.Canvas;

import java.util.List;


public class PressurePlate extends AreaEntity implements Logic {
    ///Pressure plates have specific sprites
    private final Sprite sprite;
    ///Signals if pressure plates are active
    private Logic signal;
    ///Shows if it is pressed on
    private boolean isPressed;

    /**
     * Default AreaEntity constructor
     *
     * @param area        (Area): Owner area. Not null
     * @param orientation (Orientation): Initial orientation of the entity in the Area. Not null
     * @param position    (DiscreteCoordinate): Initial position of the entity in the Area. Not null
     */
    public PressurePlate(Area area, Orientation orientation, DiscreteCoordinates position, Logic signal) {
        super(area, orientation, position);
        this.signal = signal;
        sprite = new RPGSprite("GroundPlateOff", 1, 1, this);
    }

    /**
     * Renders itself on specified canvas.
     *
     * @param canvas target, not null
     */
    public void draw(Canvas canvas) {
        sprite.draw(canvas);
    }

    /**
     * Getter for current cells
     *
     * @return (List < DiscreteCoordinates >)
     */
    public DiscreteCoordinates getCoordinates() {
        return new DiscreteCoordinates((int) super.getPosition().getX(), (int) super.getPosition().getY());
    }

    /**
     * Getter for the current cells
     *
     * @return (List < DiscreteCoordinates >): current coordinates
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return List.of(this.getCoordinates());
    }

    @Override
    public boolean takeCellSpace() {
        return false;
    }

    @Override
    public boolean isCellInteractable() {
        return true;
    }

    public boolean isOn() {
        return signal == Logic.TRUE;
    }

    /**
     * Changes the signal if the pressure plate is pressed on
     *
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    public void update(float deltaTime) {
        signal = Logic.FALSE;
        if (isPressed) {
            signal = Logic.TRUE;
        }
        isPressed = false;
        super.update(deltaTime);
    }

    ///Setter for turning the signal on
    public void turnSignalOn() {
        isPressed = true;
    }

    /**
     * @return (boolean): the negation of the state of the signal
     */
    @Override
    public boolean isOff() {
        return !isOn();
    }

    @Override
    public boolean isViewInteractable() {
        return false;
    }

    ///Capable of accepting interactions
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

}
