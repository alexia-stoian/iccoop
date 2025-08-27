package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.area.Maze;
import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.icoop.handler.ICoopItem;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.engine.actor.RPGSprite;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.RegionOfInterest;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.window.Canvas;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

///Staffs are items that can be collected and used by players
/// They can inflict life damage to enemies and destroy rocks
public class Staff extends ElementalItem implements Interactor {
    ///Remembers the number of collected keys
    public static int collectedStaff;
    ///Number of frames for animation
    final int ANIMATION_FRAMES = 8;
    ///Used to calculate frame duration
    final int ANIMATION_DURATION = 24;
    ///Staffs have specific animations
    private final Animation animation;
    ///Handler for interaction
    private final StaffInteractionHandler staffInteractionHandler = new StaffInteractionHandler();

    /**
     * Default CollectableAreaEntity constructor
     *
     * @param area        (Area): Owner area. Not null
     * @param position    (Coordinate): Initial position of the entity. Not null
     * @param orientation (Orientation): Initial orientation of the entity. Not null
     * @param element     (String): The element is serves. Not null
     */
    public Staff(Area area, Orientation orientation, DiscreteCoordinates position, String element) {
        super(area, orientation, position, element);
        String spriteName = "icoop/staff_" + element;
        final Sprite[] sprites = new Sprite[ANIMATION_FRAMES];
        for (int i = 0; i < ANIMATION_FRAMES; i++) {
            sprites[i] = new RPGSprite(spriteName, 2, 2, this, new RegionOfInterest(i * 32, 0, 32, 32), new Vector(-0.5f, 0));
        }
        animation = new Animation(ANIMATION_DURATION / ANIMATION_FRAMES, sprites);
    }

    /**
     * Renders itself on specified canvas.
     *
     * @param canvas target, not null
     */
    public void draw(Canvas canvas) {
        animation.draw(canvas);
    }

    /**
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    public void update(float deltaTime) {
        animation.update(deltaTime);
        super.update(deltaTime);
    }

    ///Changes the signal of the Maze if both staffs are collected
    public void challengeMaze() {
        if (collectedStaff == 2) {
            Maze.setSignalMaze(Logic.TRUE);
        }
    }

    ///Changes the static int and unregisters collected staff
    void unregisterStaff() {
        collectedStaff++;
        getOwnerArea().unregisterActor(this);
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

    ///Capable of commencing interactions
    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(staffInteractionHandler, isCellInteraction);
    }


    private class StaffInteractionHandler implements ICoopInteractionVisitor {
        ///Staffs can be collected by players of the same element
        ///After they are collected, the staffs are unregistered and the challenge is marked as completed
        public void interactWith(ICoopPlayer player, boolean isCellInteraction) {
            if (isCellInteraction) {
                if (Objects.equals(player.getElement(), "water") && Objects.equals(element(), "water")) {
                    player.iCoopInventory.addPocketItem(ICoopItem.WATERSTAFF, 1);
                    unregisterStaff();
                    challengeMaze();
                }

                if (Objects.equals(player.getElement(), "fire") && Objects.equals(element(), "fire")) {
                    player.iCoopInventory.addPocketItem(ICoopItem.FIRESTAFF, 1);
                    unregisterStaff();
                    challengeMaze();
                }
            }
        }
    }
}
