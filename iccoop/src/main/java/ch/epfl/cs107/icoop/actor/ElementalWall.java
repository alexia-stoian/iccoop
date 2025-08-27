package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.AreaEntity;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.RPGSprite;
import ch.epfl.cs107.play.engine.actor.Sprite;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.window.Canvas;

import java.util.List;

///Elemental walls present one of the players' elements
/// They can cause life damage to the player or act as obstacles in their paths
public class ElementalWall extends AreaEntity implements ElementalEntity, Interactor, Interactable {
    ///The element is serves
    private final String element;
    ///If it is active (drawn) or not
    private final Logic signal;
    ///Vector for all sprites
    private final Sprite[] wallSprites;
    ///Handler for interactions
    private final ElementalWallInteractionHandler elementalWallInteractionHandler = new ElementalWallInteractionHandler();
    ///Walls have a specific sprite
    String sprite;


    /**
     * Default AreaEntity constructor
     *
     * @param area        (Area): Owner area. Not null
     * @param orientation (Orientation): Initial orientation of the entity in the Area. Not null
     * @param position    (DiscreteCoordinate): Initial position of the entity in the Area. Not null
     * @param signal      (Logic): Signals if it is drawn or not
     * @param element     (String): The element it serves. Not null
     */
    public ElementalWall(Area area, Orientation orientation, DiscreteCoordinates position, Logic signal, String element) {
        super(area, orientation, position);

        this.signal = signal;
        this.element = element;
        sprite = element + "_wall";
        wallSprites = RPGSprite.extractSprites(sprite, 4, 1, 1, this, Vector.ZERO, 256, 256);

    }

    public String element() {
        return element;
    }

    /**
     * Renders itself on specified canvas.
     *
     * @param canvas target, not null
     */
    public void draw(Canvas canvas) {
        if (isActive()) {
            wallSprites[getOrientation().ordinal()].draw(canvas);
        }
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

    @Override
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

    ///Unregisters wall if it is exploded
    public void explode() {
        getOwnerArea().unregisterActor(this);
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

    ///Elemental Walls can accept interactions
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

    ///Elemental walls can commence interactions
    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(elementalWallInteractionHandler, isCellInteraction);
    }

    /**
     * Checks if the signal is true or false
     *
     * @return (boolean)
     */
    public boolean isActive() {
        return signal.isOff();
    }


    private class ElementalWallInteractionHandler implements ICoopInteractionVisitor {

        ///If the player is not immune to its element damage
        ///1 heath point will be taken from its life
        public void interactWith(ICoopPlayer player, boolean isCellInteraction) {
            if (isCellInteraction) {
                if (isActive()) {
                    if ((player.element().equals("water") && !player.isImmuneWaterDamage()) || (player.element().equals("fire") && !player.isImmuneFireDamage())) {
                        player.modifyHealthPoints(1);
                    }
                }
            }
        }

    }
}
