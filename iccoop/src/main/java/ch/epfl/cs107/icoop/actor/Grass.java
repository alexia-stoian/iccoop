package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.window.Canvas;

import java.util.List;


public class Grass extends AreaEntity implements Interactable {
    final int ANIMATION_DURATION = 24;
    ///Grass has a specific sprite
    private final Sprite sprite;
    ///Grass has specific animation when being cut
    private Animation animation;
    ///State of being
    private boolean isCut = false;

    /**
     * Default AreaEntity constructor
     *
     * @param owner       (Area): Owner area. Not null
     * @param orientation (Orientation): Initial orientation of the entity in the Area. Not null
     * @param coordinates (DiscreteCoordinate): Initial position of the entity in the Area. Not null
     */
    public Grass(Area owner, Orientation orientation, DiscreteCoordinates coordinates) {
        super(owner, orientation, coordinates);
        sprite = new Sprite("icoop/grass", 1, 1, this);
    }

    ///Changes to animation when is being cut
    public void cutGrassAnimation() {
        isCut = true;
        animation = new Animation("icoop/grass.sliced", 3, 1, 1, this, 32, 32, ANIMATION_DURATION / 5, false);

    }

    /**
     * Renders itself on specified canvas, until it is cut
     *
     * @param canvas target, not null
     */
    public void draw(Canvas canvas) {
        super.draw(canvas);
        if (!isCut) {
            sprite.draw(canvas);
        } else if (!animation.isCompleted()) {
            animation.draw(canvas);
        }
    }

    /**
     * Depending on the state of the grass, grass changes its animation, then disappears
     *
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    public void update(float deltaTime) {
        super.update(deltaTime);
        if (isCut && !animation.isCompleted()) {
            animation.update(deltaTime);

        }
        if (isCut && animation.isCompleted()) {
            getOwnerArea().unregisterActor(this);
        }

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
}
