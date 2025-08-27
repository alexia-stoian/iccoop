package ch.epfl.cs107.icoop.actor.unstoppable;

import ch.epfl.cs107.icoop.actor.Enemy;
import ch.epfl.cs107.icoop.actor.Explosive;
import ch.epfl.cs107.icoop.actor.ICoopPlayer;
import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.window.Canvas;

import java.util.Collections;
import java.util.List;

///Fire is a type of projectile that causes fire damage.
/// It disappears after causing the damage.
public class Fire extends Projectile implements Interactor {
    ///A flame has a specific animation
    private final Animation anim;
    ///Handler for interactions
    private final FireInteractionHandler fireInteractionHandler = new FireInteractionHandler();

    /**
     * Default Fire constructor
     *
     * @param area           (Area): Owner area. Not null
     * @param orientation    (Orientation): Initial orientation of the entity in the ICoopArea. Not null
     * @param coords         (DiscreteCoordinate): Initial position of the entity in the ICoopArea. Not null
     * @param speed          (int): Initial speed of the entity in the ICoopArea.
     * @param distance(int): The maximum distance it can travel in the ICoopArea.
     */
    public Fire(Area area, Orientation orientation, DiscreteCoordinates coords, int speed, int distance) {
        super(area, orientation, coords, speed, distance);
        anim = new Animation("icoop/fire", 7, 1, 1, this, 16, 16, 4, true);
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

    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(fireInteractionHandler, isCellInteraction);
    }

    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

    /**
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        anim.update(deltaTime);
        super.update(deltaTime);
    }

    /**
     * Renders itself on specified canvas.
     *
     * @param canvas target, not null
     */
    public void draw(Canvas canvas) {
        anim.draw(canvas);
    }

    private static class FireInteractionHandler implements ICoopInteractionVisitor {

        ///Interaction with a player results in damage if the player is not immune to fire damage
        public void interactWith(ICoopPlayer player, boolean isCellInteraction) {
            if (isCellInteraction && !player.isImmuneFireDamage()) {
                player.modifyHealthPoints(1);
            }
        }

        ///Interaction with an explosive makes the explosive explode
        public void interactWith(Explosive explosive, boolean isCellInteraction) {
            if (isCellInteraction) {
                explosive.explode();
            }
        }

        ///Interaction with an enemy causes fire damage if the enemy is vulnerable to fire damage
        public void interactWith(Enemy enemy, boolean isCellInteraction) {
            if (isCellInteraction && enemy.getFireVulnerability()) {
                enemy.modifyHealthPoints(1);
            }
        }
    }
}
