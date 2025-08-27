package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.area.Arena;
import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.icoop.handler.ICoopItem;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.window.Canvas;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

///Keys are collectable items which open the teleporter
public class Key extends ElementalItem implements Logic, Interactor {
    ///Remembers the number of collected keys
    private static int collectedKeys;
    ///Handler for interactions
    private final KeyInteractionHandler keyInteractionHandler = new KeyInteractionHandler();
    ///Signals if the key is collected or not
    private Logic signal;
    ///Keys have specific sprites
    private Sprite sprite;

    /**
     * Default CollectableAreaEntity constructor
     *
     * @param area        (Area): Owner area. Not null
     * @param position    (Coordinate): Initial position of the entity. Not null
     * @param orientation (Orientation): Initial orientation of the entity. Not null
     * @param element     (String): The element is serves. Not null
     * @param signal      (Logic): If the key is collected or not
     */
    public Key(Area area, Orientation orientation, DiscreteCoordinates position, String element, Logic signal) {
        super(area, orientation, position, element);
        this.signal = signal;
        if (Objects.equals(element, "water")) {
            sprite = new Sprite("icoop/key_blue", 0.6f, 0.6f, this);
        }
        if (Objects.equals(element, "fire")) {
            sprite = new Sprite("icoop/key_red", 0.6f, 0.6f, this);
        }
    }

    /**
     * Renders itself on specified canvas.
     *
     * @param canvas target, not null
     */
    public void draw(Canvas canvas) {
        sprite.draw(canvas);
    }

    ///Changes the signal of the Arena if both keys are collected
    public void challengeArena() {
        if (collectedKeys == 2) {
            Arena.setSignalArena(Logic.TRUE);
        }
    }

    ///Changes the static int and unregisters collected key
    public void unregisterKey() {
        collectedKeys++;
        getOwnerArea().unregisterActor(this);
    }

    ///Turns signal on
    public void turnSignalOn() {
        signal = Logic.TRUE;
    }

    /**
     * Getter for state of the signal
     *
     * @return (boolean)
     */
    public boolean isOn() {
        return signal == Logic.TRUE;
    }

    ///Returns false
    @Override
    public boolean isOff() {
        return false;
    }

    @Override
    public List<DiscreteCoordinates> getFieldOfViewCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates().jump(getOrientation().toVector()));
    }

    @Override
    public boolean wantsCellInteraction() {
        return true;
    }

    @Override
    public boolean wantsViewInteraction() {
        return true;
    }

    ///Keys are capable of commencing interactions
    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(keyInteractionHandler, isCellInteraction);
    }

    private class KeyInteractionHandler implements ICoopInteractionVisitor {
        ///Keys can be collected by players of the same element
        ///After they are collected, the keys are unregistered and the challenge is marked as completed
        public void interactWith(ICoopPlayer player, boolean isCellInteraction) {
            if (isCellInteraction) {
                if (Objects.equals(player.getElement(), "water") && Objects.equals(element(), "water")) {
                    player.iCoopInventory.addPocketItem(ICoopItem.BLUEKEY, 1);
                    turnSignalOn();
                    unregisterKey();
                    challengeArena();
                }
                if (Objects.equals(player.getElement(), "fire") && Objects.equals(element(), "fire")) {
                    player.iCoopInventory.addPocketItem(ICoopItem.FIREKEY, 1);
                    turnSignalOn();
                    unregisterKey();
                    challengeArena();
                }
            }
        }
    }
}
