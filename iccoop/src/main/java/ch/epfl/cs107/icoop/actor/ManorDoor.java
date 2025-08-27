package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.KeyBindings;
import ch.epfl.cs107.icoop.area.Arena;
import ch.epfl.cs107.icoop.area.Maze;
import ch.epfl.cs107.icoop.area.OrbWay;
import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Dialog;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.window.Canvas;
import ch.epfl.cs107.play.window.Keyboard;

///ManorDoor displays what the game expects of the players
///It displays dialogues according to the state of the game
public class ManorDoor extends Door implements Interactable {
    ///Signals what type of dialog should be displayed
    private Logic signal;
    ///A dialog is displayed when in contact with a player
    private Dialog dialog;

    /**
     * ManorDoor constructor
     *
     * @param areaName         (String): Name of new area. Not null
     * @param enterCoordinates (DiscreteCoordinates): Initial coordinates of the player in the new ICoopArea. Not null
     * @param signal           (Logic): Signal is true if the dialog of the door is active
     * @param belongArea       (Area): The owner area of the door. Not null
     * @param mainCell:        (DiscreteCoordinates):The coordinates in the owner area. Not null
     * @param othCoordinates   (DiscreteCoordinates): Other coordinates for the door in the owner area. Can be null
     */
    public ManorDoor(String areaName, DiscreteCoordinates[] enterCoordinates, Logic signal, Area belongArea, DiscreteCoordinates mainCell, DiscreteCoordinates... othCoordinates) {
        super(areaName, enterCoordinates, signal, belongArea, mainCell, othCoordinates);
        this.signal = signal;
    }

    /**
     * Renders itself on specified canvas.
     *
     * @param canvas target, not null
     */
    public void draw(Canvas canvas) {
        if (dialog != null)
            dialog.draw(canvas);
    }

    ///Setter for the signal
    public void setDialogue(Dialog dialog) {
        if (this.dialog != null) return;
        this.dialog = dialog;
    }

    /**
     * Getter for the signal
     *
     * @return (boolean): the state of the signal
     */
    public boolean getSignal() {
        return signal == Logic.TRUE;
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
        return true;
    }

    /**
     * If the dialog is not null and not yet completed, it will be displayed
     * The signal will be changed when all challenges are done
     *
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    public void update(float deltaTime) {
        if (Arena.getSignalArena().isOn() && Maze.getSignalMaze().isOn() && OrbWay.getSignalOrbway().isOn()) {
            signal = Logic.TRUE;
        }
        if (dialog != null && !dialog.isCompleted()) {
            Keyboard kbd = getOwnerArea().getKeyboard();
            if (kbd.get(KeyBindings.NEXT_DIALOG).isPressed()) {
                dialog.update(deltaTime);
            }
            if (dialog.isCompleted()) {
                dialog = null;
            }
            super.update(deltaTime);
        }
    }

    ///Capable of accepting interactions
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

}

