package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.icoop.handler.ICoopItem;
import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.window.Canvas;

import java.util.List;

///Explosives are items which can be picked up by players
///They explode and give life damage
///Rocks and walls can be destroyed by them
public class Explosive extends AreaEntity implements Interactor {
    ///Used for calculating frame duration
    final int ANIMATION_DURATION = 24;
    ///Explosives have special sprites
    Sprite sprite;
    ///Handler for interaction
    ExplosiveInteractionHandler explosiveInteractionHandler = new ExplosiveInteractionHandler();
    ///An explosive is activated if it is about to explode
    private boolean activated;
    ///The time after activation and before explosion
    private float timer;
    ///An explosive can explode
    private boolean exploaded;
    ///Explosives have special animations
    private Animation animation;

    /**
     * Default AreaEntity constructor
     *
     * @param owner       (Area): Owner area. Not null
     * @param orientation (Orientation): Initial orientation of the entity in the Area. Not null
     * @param coordinates (DiscreteCoordinate): Initial position of the entity in the Area. Not null
     * @param spriteName  (String): Name of the sprite. Not null
     */
    public Explosive(Area owner, Orientation orientation, DiscreteCoordinates coordinates, String spriteName) {
        super(owner, orientation, coordinates);
        this.sprite = new Sprite(spriteName, 1.f, 1.f, this);
        exploaded = false;
        activated = false;
        timer = 3;
        animation = new Animation("icoop/explosive", 2, 1, 1, this, 16, 16, ANIMATION_DURATION / 2, true);
    }

    public List<DiscreteCoordinates> getFieldOfViewCells() {
        DiscreteCoordinates coordinates = getCurrentMainCellCoordinates();
        return coordinates.getNeighbours();
    }

    @Override
    public boolean wantsCellInteraction() {
        return true;
    }

    @Override
    public boolean wantsViewInteraction() {
        return true;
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
     * Getter for current cells
     *
     * @return (List < DiscreteCoordinates >)
     */
    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return List.of(this.getCoordinates());
    }

    ///The timer starts, but the explosion is not yet done
    public void explode() {
        activated = true;
        exploaded = false;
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
        if (this.activated) {
            timer -= deltaTime;
            animation.update(deltaTime);
            if (timer <= 0) {
                animation = new Animation("icoop/explosion", 7, 1, 1, this, 32, 32, ANIMATION_DURATION / 4, false);
                timer = 1;
                if (animation.isCompleted()) {
                    exploaded = true;
                    activated = true;
                    animation.update(deltaTime);
                }
                exploaded = true;
                getOwnerArea().unregisterActor(this);

            }
        }

        super.update(deltaTime);
    }

    /**
     * Getter for the state of being exploded
     *
     * @return (boolean): true if it is exploded, false otherwise
     */
    public boolean isExploaded() {
        return exploaded;
    }

    @Override
    public boolean takeCellSpace() {
        return false;
    }

    @Override
    public boolean isCellInteractable() {
        return true;
    }

    /**
     * Getter for the state of being activated
     *
     * @return (boolean): true if it is activated, false otherwise
     */
    public boolean getActivated() {
        return activated;
    }

    @Override
    public boolean isViewInteractable() {
        return true;
    }

    ///Explosives accept interactions
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

    ///Explosives initialize interactions
    public void interactWith(Interactable other, boolean isCellInteraction) {
        if (other.getClass() != this.getClass() || !this.equals(other))
            other.acceptInteraction(explosiveInteractionHandler, isCellInteraction);
    }

    ///Used to unregister explosives
    void unregisterExplosive() {
        getOwnerArea().unregisterActor(this);
    }


    private class ExplosiveInteractionHandler implements ICoopInteractionVisitor {
        ///If the explosion is finished, rocks also explode
        public void interactWith(Rock rock, boolean isCellInteraction) {
            if (isExploaded()) {
                rock.destroy();
            }
        }

        ///Other explosives also explode when interacting
        public void interactWith(Explosive other, boolean isCellInteraction) {
            other.explode();
        }

        ///If the explosive is not activated, the player adds it to its inventory
        /// If it is exploding, the player takes life damage
        public void interactWith(ICoopPlayer player, boolean isCellInteraction) {
            if (isCellInteraction && !getActivated()) {
                player.iCoopInventory.addPocketItem(ICoopItem.EXPLOSIVE, 1);
                unregisterExplosive();
            }
            if (isExploaded()) {
                player.modifyHealthPoints(2);
            }
        }

        ///If the explosive explodes, the wall is destroyed
        public void interactWith(ElementalWall wall, boolean isCellInteraction) {
            if (isExploaded())
                wall.explode();
        }
    }


}
