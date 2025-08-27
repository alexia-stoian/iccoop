package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.window.Canvas;

import java.util.Objects;

public class Rock extends Obstacle {
    ///Rocks have specific sprites
    private final Sprite sprite;
    ///Rocks can be destroyable or not
    private final boolean isDestroyable;

    public Rock(Area owner, Orientation orientation, DiscreteCoordinates coordinates, String spriteName) {
        super(owner, orientation, coordinates);
        isDestroyable = Objects.equals(spriteName, "rock.1");
        this.sprite = new Sprite(spriteName, 1.f, 1.f, this);
    }

    /**
     * Getter for the possibility of being destroyed
     *
     * @return (boolean)
     */
    public boolean isDestroyable() {
        return isDestroyable;
    }

    /**
     * Renders itself on specified canvas.
     *
     * @param canvas target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        sprite.draw(canvas);
    }

    ///Unregisters rocks if they are destroyed
    public void destroy() {
        getOwnerArea().unregisterActor(this);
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

}
