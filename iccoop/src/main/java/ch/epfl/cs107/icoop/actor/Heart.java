package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.window.Canvas;

import java.util.List;

///Heart is a type of Collectable Item that restore 1 point to the Health of the Player.
/// The Player can collect it by going through it.
public class Heart extends ICoopCollectable implements Interactable {
    ///Used to calculate frame duration
    final int ANIMATION_DURATION = 24;
    ///Hearts have specific animations
    private final Animation animation;

    /**
     * Default Heart constructor
     *
     * @param area        (Area): Owner area. Not null
     * @param orientation (Orientation): Initial orientation of the entity in the ICoopArea. Not null
     * @param position    (DiscreteCoordinate): Initial position of the entity in the ICoopArea. Not null
     */
    public Heart(Area area, Orientation orientation, DiscreteCoordinates position) {
        super(area, orientation, position);
        animation = new Animation("icoop/heart", 4, 1, 1, this, 16, 16,
                ANIMATION_DURATION / 4, true);
    }

    @Override
    public boolean isCellInteractable() {
        return true;
    }

    @Override
    public boolean takeCellSpace() {
        return false;
    }

    @Override
    public boolean isViewInteractable() {
        return false;
    }

    /**
     * Renders itself on specified canvas.
     *
     * @param canvas target, not null
     */
    public void draw(Canvas canvas) {
        if (!animation.isCompleted())
            animation.draw(canvas);
    }

    /**
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    public void update(float deltaTime) {
        animation.update(deltaTime);
    }

    /**
     * Getter for current cells
     *
     * @return (List < DiscreteCoordinates >)
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return List.of(this.getCoordinates());
    }

    ///Used to unregister hearts
    public void unregisterHeart() {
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

    ///Hearts are responsive to interactions
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

}
