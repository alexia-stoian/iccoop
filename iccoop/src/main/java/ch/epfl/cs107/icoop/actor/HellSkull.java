package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.actor.unstoppable.Fire;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.engine.actor.OrientedAnimation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.math.random.RandomGenerator;
import ch.epfl.cs107.play.window.Canvas;

import java.util.ArrayList;
import java.util.List;

///HellSkulls are enemies that throw flames at random intervals
/// They inflict life damage
/// They can be killed by swords
public class HellSkull extends Enemy {
    private static final int ANIMATION_DURATION = 12;
    private final OrientedAnimation OrintAnim;
    private final Animation vanish = new Animation("icoop/vanish", 7, 2, 2, this, 32, 32, new
            Vector(-0.5f, 0f), ANIMATION_DURATION / 7, false);
    ///HellSkulls have specific animations
    Orientation[] orders = new Orientation[]{Orientation.UP, Orientation.LEFT, Orientation.DOWN, Orientation.RIGHT};
    ///Shows the time between two flames, generated randomly
    private float timeFlame;
    ///Remembers the deltaTime
    private float x;

    /**
     * Default MovableAreaEntity constructor
     *
     * @param area        (Area): Owner area. Not null
     * @param orientation (Orientation): Initial orientation of the entity. Not null
     * @param position    (Coordinate): Initial position of the entity. Not null
     */
    public HellSkull(Area area, Orientation orientation, DiscreteCoordinates position) {
        super(area, orientation, position, "icoop/flameskull", new ArrayList<>(List.of(true, true, false)), 1);
        OrintAnim = new OrientedAnimation("icoop/flameskull", ANIMATION_DURATION / 3, this, new Vector(-0.5f, -0.5f), orders, 3, 2, 2, 32, 32, true);

    }

    /**
     * Every random timeFlame period a new flame gets registered
     * If it is not alive, the skull vanishes
     *
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {

        if (timeFlame <= x) {
            timeFlame = RandomGenerator.getInstance().nextFloat(0.5f, 2f);
            x = 0;
            getOwnerArea().registerActor(new Fire(getOwnerArea(), getOrientation(), new DiscreteCoordinates(getCurrentMainCellCoordinates().x + 1, getCurrentMainCellCoordinates().y), 1, 25));
        } else {
            x += deltaTime;
        }

        if (isAlive()) {
            OrintAnim.update(deltaTime);
        } else {
            vanish.update(deltaTime);
        }
        super.update(deltaTime);
        if (vanish.isCompleted() && !isAlive()) {
            getOwnerArea().unregisterActor(this);
        }
    }

    /**
     * Renders itself on specified canvas if it is still alive
     *
     * @param canvas target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        if (isAlive()) {
            OrintAnim.draw(canvas);
        } else {
            vanish.draw(canvas);
        }
        super.draw(canvas);
    }

}
