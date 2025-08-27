package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.RPGSprite;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.signal.Signal;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.window.Canvas;

import java.util.Collections;
import java.util.List;

public class Lever extends AreaEntity implements Logic {
    ///Handler for interactions
    private final LeverInteractionHandler leverInteractionHandler = new LeverInteractionHandler();
    ///Levers have specific sprites
    private Sprite sprite;
    ///Signals if levers are working or not
    private Signal signal;

    /**
     * Default AreaEntity constructor
     *
     * @param area        (Area): Owner area. Not null
     * @param orientation (Orientation): Initial orientation of the entity in the Area. Not null
     * @param position    (DiscreteCoordinate): Initial position of the entity in the Area. Not null
     * @param signal      (Logic): Lever is on or off
     */
    public Lever(Area area, Orientation orientation, DiscreteCoordinates position, Logic signal) {
        super(area, orientation, position);
        this.signal = signal;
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
     * Depending on the state of the signal, levers change their animations
     *
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    public void update(float deltaTime) {
        if (signal == Logic.TRUE) {
            sprite = new RPGSprite("LeverUp", 1, 1, this);
        } else {
            sprite = new RPGSprite("LeverDown", 1, 1, this);
        }
        super.update(deltaTime);
    }

    ///Setter for turning the signal on
    public void turnSignalOn() {
        signal = Logic.TRUE;
    }

    ///Setter for turning the signal off
    public void turnSignalOff() {
        signal = Logic.FALSE;
    }

    /**
     * Getter for the signal of the lever
     *
     * @return (boolean): the state of the signal
     */
    public boolean isOn() {
        return signal == Logic.TRUE;
    }

    /**
     * @return (boolean): the negation of the state of the signal
     */
    @Override
    public boolean isOff() {
        return !isOn();
    }

    /**
     * Getter for the current cells
     *
     * @return (List < DiscreteCoordinates >): current coordinates
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    @Override
    public boolean takeCellSpace() {
        return true;
    }

    @Override
    public boolean isCellInteractable() {
        return true;
    }

    @Override
    public boolean isViewInteractable() {
        return true;
    }

    ///Capable of accepting interactions
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

    ///Capable of commencing interactions
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(leverInteractionHandler, isCellInteraction);
    }


    public class LeverInteractionHandler implements ICoopInteractionVisitor {
        ///Interaction with player gets to negation of the lever's signal
        public void interactWith(ICoopPlayer player, boolean isCellInteraction) {
            if (isCellInteraction) {
                if (isOn()) {
                    turnSignalOff();
                } else {
                    turnSignalOn();
                }
            }
        }

    }
}

