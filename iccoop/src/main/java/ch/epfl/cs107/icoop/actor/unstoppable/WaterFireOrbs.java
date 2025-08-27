package ch.epfl.cs107.icoop.actor.unstoppable;

import ch.epfl.cs107.icoop.actor.Enemy;
import ch.epfl.cs107.icoop.actor.Explosive;
import ch.epfl.cs107.icoop.actor.Rock;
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
import java.util.Objects;

///WaterFireOrbs is a type of projectile that causes fire damage or water damage depending on its element.
/// It disappears after causing damage.
public class WaterFireOrbs extends Projectile implements Interactor {
    ///The element the orb represents
    private final String element;
    ///Orbs have specific animations
    private final Animation anim;
    ///Handler for interactions
    private final WaterFireOrbsInteractionHandler waterFireOrbsInteractionHandler = new WaterFireOrbsInteractionHandler();
    ///Constant for calculating frame duration
    int ANIMATION_DURATION = 12;

    /**
     * Default WaterFireOrbs constructor
     *
     * @param area           (Area): Owner area. Not null
     * @param orientation    (Orientation): Initial orientation of the entity in the ICoopArea. Not null
     * @param coords         (DiscreteCoordinate): Initial position of the entity in the ICoopArea. Not null
     * @param speed          (float): Initial speed of the entity in the ICoopArea.
     * @param distance(int): The maximum distance it can travel in the ICoopArea.
     */
    public WaterFireOrbs(Area area, Orientation orientation, DiscreteCoordinates coords, float speed, int distance, String element) {
        super(area, orientation, coords, speed, distance);
        this.element = element;
        if (Objects.equals(element, "water")) {
            anim = new Animation("icoop/magicWaterProjectile", 4, 1, 1, this, 32, 32, ANIMATION_DURATION / 4, true);
        } else {
            anim = new Animation("icoop/magicFireProjectile", 4, 1, 1, this, 32, 32, ANIMATION_DURATION / 4, true);
        }

    }

    ///Returns the type of element of the Orb, used for the type of damage it causes
    public String getElement() {
        return element;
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
        other.acceptInteraction(waterFireOrbsInteractionHandler, isCellInteraction);
    }

    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

    /**
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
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

    ///Unregister the WaterFireOrb after it has traveled the maximum distance, or after it has caused damage
    public void unregisterWaterFireOrbs() {
        getOwnerArea().unregisterActor(this);
    }


    ///Interaction Visitor for the WaterFireOrb interactions
    private class WaterFireOrbsInteractionHandler implements ICoopInteractionVisitor {
        /// Interaction with a rock that can be destroyed result in the rock disappearing
        public void interactWith(Rock rock, boolean isCellInteraction) {
            if (isCellInteraction && rock.isDestroyable()) {
                rock.destroy();
                unregisterWaterFireOrbs();
            } else if (!rock.isDestroyable()) {
                unregisterWaterFireOrbs();
            }

        }

        ///Interaction with Explosive makes it explode
        public void interactWith(Explosive explosive, boolean isCellInteraction) {
            if (isCellInteraction) {
                explosive.explode();
                unregisterWaterFireOrbs();
            }
        }

        ///Interaction with Enemy causes damage if the Enemy is not immune to the type
        /// of damage caused the WaterFireOrb
        public void interactWith(Enemy enemy, boolean isCellInteraction) {

            if (isCellInteraction && element.equals("fire") && enemy.getFireVulnerability()) {
                enemy.modifyHealthPoints(1);
                unregisterWaterFireOrbs();
            }

            if (isCellInteraction && element.equals("water") && enemy.getWaterVulnerability()) {
                enemy.modifyHealthPoints(1);
                unregisterWaterFireOrbs();
            }
        }
    }
}