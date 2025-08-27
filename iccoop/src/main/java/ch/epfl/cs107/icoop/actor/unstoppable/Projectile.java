package ch.epfl.cs107.icoop.actor.unstoppable;


import ch.epfl.cs107.play.areagame.actor.MovableAreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;

import java.util.Collections;
import java.util.List;


public abstract class Projectile extends MovableAreaEntity implements Unstoppable {

    ///A constant for calculation the frame
    private static final int MOVE_DURATION = 4;
    ///A projectile disposes of a specific speed
    private final float speed;
    ///A projectile moves on a specific distance
    private int distance;
    ///Check if the projectile is in motion
    private boolean inMotion;

    /**
     * Default Fire constructor
     *
     * @param area           (Area): Owner area. Not null
     * @param orientation    (Orientation): Initial orientation of the entity in the ICoopArea. Not null
     * @param coords         (DiscreteCoordinate): Initial position of the entity in the ICoopArea. Not null
     * @param speed          (int): Initial speed of the projectile in the ICoopArea.
     * @param distance(int): The maximum distance it can travel int the ICoopArea.
     */
    public Projectile(Area area, Orientation orientation, DiscreteCoordinates coords, float speed, int distance) {
        super(area, orientation, coords);
        this.distance = distance;
        this.speed = speed;
        inMotion = true;
    }

    /**
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    public void update(float deltaTime) {
        if (inMotion) {
            distance--;
            move((int) (MOVE_DURATION / speed));
        }
        if (distance <= 0) {
            inMotion = false;
            getOwnerArea().unregisterActor(this);
        }
        super.update(deltaTime);
    }

    @Override
    public List<DiscreteCoordinates> getCurrentCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates());
    }

    @Override
    public boolean takeCellSpace() {
        return false;
    }

    @Override
    public boolean isCellInteractable() {
        return false;
    }

    @Override
    public boolean isViewInteractable() {
        return false;
    }
}
