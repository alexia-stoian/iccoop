package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.actor.unstoppable.WaterFireOrbs;
import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.actor.MovableAreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.engine.actor.OrientedAnimation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static ch.epfl.cs107.play.math.Orientation.*;


///Enemies have a list of vulnerabilities
///They can take different types of damage
///They also inflict different types of damage
public abstract class Enemy extends MovableAreaEntity implements Interactor {
    ///Each enemy requires a specific animation
    final Vector anchor = new Vector(0, 0);
    final int ANIMATION_DURATION = 24;
    final Orientation[] orders = {DOWN, RIGHT, UP, LEFT};
    private final OrientedAnimation OrintAnim;
    private final Animation vanish = new Animation("icoop/vanish", 7, 2, 2, this, 32, 32, new
            Vector(-0.5f, 0f), ANIMATION_DURATION / 7, false);
    ///Handler for interactions
    private final EnemyInteractionHandler interactionHandler;
    ///Physical, water, fire vulnerabilities
    private final ArrayList<Boolean> vulnerabilities;
    ///Enemies present of a number of health points
    private int healthPoints;


    /**
     * Default MovableAreaEntity constructor
     *
     * @param area        (Area): Owner area. Not null
     * @param orientation (Orientation): Initial orientation of the entity. Not null
     * @param position    (Coordinate): Initial position of the entity. Not null
     * @param spriteName  (String):
     */
    public Enemy(Area area, Orientation orientation, DiscreteCoordinates position, String spriteName, ArrayList<Boolean> vulnerab, int health) {
        super(area, orientation, position);
        healthPoints = health;
        OrintAnim = new OrientedAnimation(spriteName, ANIMATION_DURATION, this, anchor, orders, 4, 1, 2, 16, 32, true);
        this.vulnerabilities = vulnerab;
        interactionHandler = new EnemyInteractionHandler();
    }

    /**
     * Checks if the enemy is vulnerable to water damage
     *
     * @return (boolean)
     */
    public boolean getWaterVulnerability() {
        return vulnerabilities.get(1);
    }

    /**
     * Checks if the enemy is vulnerable to fire damage
     *
     * @return (boolean)
     */
    public boolean getFireVulnerability() {
        return vulnerabilities.get(2);
    }

    /**
     * CHealth points get modified by the given param
     *
     * @param i (int): the number of points that need to be subtracted
     */
    public void modifyHealthPoints(int i) {
        healthPoints -= i;
    }

    /**
     * Checks if enemies are alive, if not, they vanish
     *
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    public void update(float deltaTime) {
        if (isAlive()) {
            OrintAnim.update(deltaTime);
        }
        super.update(deltaTime);
        if (healthPoints <= 0) {
            vanish.update(deltaTime);
        }
        if (healthPoints <= 0 && vanish.isCompleted()) {
            getOwnerArea().unregisterActor(this);
        }
    }

    ///Checks if the enemy is still alive
    /// a boolean will be returned
    public Boolean isAlive() {
        return healthPoints > 0;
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

    public List<DiscreteCoordinates> getFieldOfViewCells() {
        return List.of(getCurrentMainCellCoordinates().jump(DOWN.toVector()), getCurrentMainCellCoordinates().jump(UP.toVector()), getCurrentMainCellCoordinates().jump(LEFT.toVector()), getCurrentMainCellCoordinates().jump(RIGHT.toVector()));
    }

    @Override
    public boolean wantsCellInteraction() {
        return true;
    }

    @Override
    public boolean wantsViewInteraction() {
        return true;
    }

    ///Enemies are able to commence interactions
    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(interactionHandler, isCellInteraction);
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

    private class EnemyInteractionHandler implements ICoopInteractionVisitor {
        ///The enemy takes life damage if it interacts with orbs of the same
        ///element as its vulnerability
        public void interactWith(WaterFireOrbs waterFireOrbs, boolean isCellInteraction) {
            if (getFireVulnerability() && waterFireOrbs.getElement().equals("fire")) {
                modifyHealthPoints(1);
            }
            if (getWaterVulnerability() && waterFireOrbs.getElement().equals("water")) {
                modifyHealthPoints(1);
            }

        }

        ///Enemies get life damage if in contact with swords
        public void interactWith(ICoopPlayer player, boolean isCellInteraction) {
            if (!isCellInteraction && player.getState().equals("attackSword")) {
                modifyHealthPoints(1);
            }
        }

    }
}
