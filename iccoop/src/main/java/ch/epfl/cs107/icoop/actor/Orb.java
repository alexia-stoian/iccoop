package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.KeyBindings;
import ch.epfl.cs107.icoop.area.OrbWay;
import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.engine.actor.Dialog;
import ch.epfl.cs107.play.engine.actor.RPGSprite;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.RegionOfInterest;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.window.Canvas;
import ch.epfl.cs107.play.window.Keyboard;

import java.util.List;
import java.util.Objects;

///Orbs are elemental items that give characters of the same element
///immunity from damage of the same element
public class Orb extends ElementalItem {
    ///Remembers the number of collected orbs
    private static int collectedOrbs;
    ///Used to calculate frame duration
    final int ANIMATION_FRAMES = 6;
    final int ANIMATION_DURATION = 24;
    ///Orbs have specific animations
    private final Animation animation;
    int spriteYDelta;
    ///Specific dialog when collected
    private Dialog dialog;
    ///Remembers if the dialog is displayed
    private boolean displayDialog;

    /**
     * Default CollectableAreaEntity constructor
     *
     * @param area        (Area): Owner area. Not null
     * @param position    (Coordinate): Initial position of the entity. Not null
     * @param orientation (Orientation): Initial orientation of the entity. Not null
     * @param element     (String): The element is serves. Not null
     */
    public Orb(Area area, Orientation orientation, DiscreteCoordinates position, String element) {
        super(area, orientation, position, element);
        if (Objects.equals(element, "water")) {
            spriteYDelta = 0;
            dialog = new Dialog("orb_water_msg");
        } else {
            spriteYDelta = 64;
            dialog = new Dialog("orb_fire_msg");
        }
        final Sprite[] sprites = new Sprite[ANIMATION_FRAMES];
        for (int i = 0; i < ANIMATION_FRAMES; i++) {
            sprites[i] = new RPGSprite("icoop/orb", 1, 1, this, new RegionOfInterest(i * 32, spriteYDelta, 32, 32));
        }
        animation = new Animation(ANIMATION_DURATION / ANIMATION_FRAMES, sprites);

    }

    @Override
    public boolean isCellInteractable() {
        return true;
    }

    /**
     * Renders itself on specified canvas, as well as the dialog (if not null)
     *
     * @param canvas target, not null
     */
    public void draw(Canvas canvas) {
        animation.draw(canvas);
        if (dialog != null && displayDialog)
            dialog.draw(canvas);
    }

    ///The dialog is displayed and the area is resumed
    public void modifyTrueDisplayDialog() {
        displayDialog = true;
        getOwnerArea().requestResume();
    }

    /**
     * When interacting, a dialogue is displayed before orbs are collected
     *
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    public void update(float deltaTime) {
        Keyboard kbd = getOwnerArea().getKeyboard();
        if (animation != null)
            animation.update(deltaTime);
        if (displayDialog && dialog != null) {
            getOwnerArea().requestPause();
            dialog.update(deltaTime);
            if (kbd.get(KeyBindings.NEXT_DIALOG).isPressed()) {
                displayDialog = false;
                dialog = null;
                getOwnerArea().requestResume();
                unregisterOrb();
            }
        }
        super.update(deltaTime);

    }

    ///Changes the signal of the OrbWay if both orbs are collected
    public void challengeOrbway() {
        if (collectedOrbs == 2) {
            OrbWay.setSignalOrbway(Logic.TRUE);
        }
    }

    ///Changes the static int and unregisters collected key
    public void unregisterOrb() {
        collectedOrbs++;
        getOwnerArea().unregisterActor(this);
    }

    /**
     * Getter for coordinates
     *
     * @return (DiscreteCoordinates)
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

    ///Capable of accepting interactions
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);

    }

    public enum OrbType {
        WATER("water", new Dialog("orb_water_msg"), 0),
        FIRE("fire", new Dialog("orb_fire_msg"), 64);
        final String element;
        final Dialog dialog;
        final int spriteYDelta;

        OrbType(String element, Dialog dialog, int spriteYDelta) {
            this.element = element;
            this.dialog = dialog;
            this.spriteYDelta = spriteYDelta;
        }
    }

}
