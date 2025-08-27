package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.engine.actor.Animation;
import ch.epfl.cs107.play.engine.actor.OrientedAnimation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.math.random.RandomGenerator;
import ch.epfl.cs107.play.window.Canvas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static ch.epfl.cs107.play.math.DiscreteCoordinates.distanceBetween;
import static ch.epfl.cs107.play.math.Orientation.*;

///BombFoe is a type of Enemy that follows the ICoopPlayer if it is in its field of view
/// it drops bombs and it is immune to Fire damage
/// It has three states it can be in:
/// idle(moving randomly or not at all)
/// attacking(following the ICoopPlayer
/// protecting(protecting itself, it can not be damaged)
public class BombFoe extends Enemy {
    ///Used to create the animation variables
    final Vector anchor = new Vector(-0.5f, 0);
    final Orientation[] orders = {DOWN, RIGHT, UP, LEFT};
    ///Used to calculate the frame
    final int speedFactor = 2;
    ///The specific animation
    private final Animation vanish = new Animation("icoop/vanish", 7, 2, 2, this, 32, 32, new Vector(-0.5f, 0f), ANIMATION_DURATION / 7, false);
    ///Handler for interactions
    private final BombFoeInteraction bombFoeInteraction;
    ///The amount of health
    int healthPoint = 2;
    ///Representing the state
    private String state;
    ///BombFoe has a specific animation
    private OrientedAnimation OrintAnim;
    ///The time BombFoe stay in the idle state
    private float idleTime;
    ///The player that is followed
    private ICoopPlayer target;

    /**
     * Default MovableAreaEntity constructor
     *
     * @param area        (Area): Owner area. Not null
     * @param orientation (Orientation): Initial orientation of the Enemy. Not null
     * @param position    (Coordinate): Initial position of the entity Enemy. Not null
     * @param spriteName  (String): The name of the Sprite use for the Animation
     */
    public BombFoe(Area area, Orientation orientation, DiscreteCoordinates position, String spriteName) {
        super(area, orientation, position, spriteName, new ArrayList<>(List.of(true, false, true)), 3);
        state = "idle";
        OrintAnim = new OrientedAnimation("icoop/bombFoe", ANIMATION_DURATION / 3, this, anchor, orders, 4, 2, 2, 32, 32, true);
        bombFoeInteraction = new BombFoeInteraction();
    }

    ///getFieldOfViewCells returns BombFoe's current field of view cells coordinates, depending on the state it is in
    @Override
    public List<DiscreteCoordinates> getFieldOfViewCells() {
        if (state.equals("idle")) {
            ArrayList<DiscreteCoordinates> view = new ArrayList<>();
            DiscreteCoordinates coordinates = getCurrentMainCellCoordinates();
            DiscreteCoordinates coordinatesToAdd = null;
            for (int i = 0; i < 8; i++) {
                if (getOrientation() == DOWN) {
                    coordinatesToAdd = new DiscreteCoordinates(coordinates.x, coordinates.y - i - 1);

                } else if (getOrientation() == UP) {
                    coordinatesToAdd = new DiscreteCoordinates(coordinates.x, coordinates.y + i + 1);

                } else if (getOrientation() == LEFT) {
                    coordinatesToAdd = new DiscreteCoordinates(coordinates.x - i - 1, coordinates.y);

                } else if (getOrientation() == RIGHT) {
                    coordinatesToAdd = new DiscreteCoordinates(coordinates.x + i + 1, coordinates.y);
                }
                view.add(coordinatesToAdd);
            }
            return view;
        } else {
            return Collections.singletonList(getCurrentMainCellCoordinates().jump(getOrientation().toVector()));
        }
    }

    ///Simulates the random movement while in the idle state
    public void moveRandom() {
        double randDouble = RandomGenerator.getInstance().nextDouble();
        if (randDouble <= 0.4) {
            int randomDirection = RandomGenerator.getInstance().nextInt(4);
            orientate(orders[randomDirection]);
        }
        move(ANIMATION_DURATION / speedFactor);
    }

    /**
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        if (state.equals("idle")) {
            moveRandom();
            idleTime += deltaTime;
        } else if (state.equals("attacking")) {
            moveToTarget();
            if (distanceBetween(getCurrentMainCellCoordinates(), target.getCurrentCells().getFirst()) <= 2.0f) {
                Explosive e = new Explosive(getOwnerArea(), DOWN, getCurrentMainCellCoordinates().jump(getOrientation().toVector()), "icoop/explosive");
                getOwnerArea().registerActor(e);
                e.explode();
                state = "protecting";
                idleTime = 0;
                OrintAnim = new OrientedAnimation("icoop/bombFoe.protecting", ANIMATION_DURATION / 3, this, anchor, orders, 4, 2, 2, 32, 32, false);
            }
        } else if (state.equals("protecting")) {
            idleTime += deltaTime;
            if (idleTime >= 5) {
                state = "idle";
                OrintAnim = new OrientedAnimation("icoop/bombFoe", ANIMATION_DURATION / 3, this, anchor, orders, 4, 2, 2, 32, 32, true);
            }
        }
        if (isAlive()) {
            OrintAnim.update(deltaTime);
        } else {
            vanish.update(deltaTime);
        }
        if (vanish.isCompleted() && !isAlive()) {
            getOwnerArea().unregisterActor(this);
        }
        super.update(deltaTime);
    }

    /**
     * Renders itself on specified canvas.
     *
     * @param canvas target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        if (isAlive()) OrintAnim.draw(canvas);
        else vanish.draw(canvas);
        super.draw(canvas);
    }

    ///Simulates the movement in attacking state
    ///Moves towards the ICoopPlayer
    public void moveToTarget() {
        Vector v = getPosition().sub(target.getPosition());
        int x = (int) v.getX();
        int y = (int) v.getY();
        state = "attacking";
        if (Math.abs(x) > Math.abs(y)) {
            Orientation o = null;
            if (x > 0) o = LEFT;
            if (x < 0) o = RIGHT;
            orientate(o);
        } else {
            Orientation o = null;
            if (y > 0) o = DOWN;
            if (y < 0) o = UP;
            orientate(o);

        }
        move(ANIMATION_DURATION / speedFactor);
    }

    ///Sets the player that it will follow
    public void setTarget(ICoopPlayer target) {
        this.target = target;
    }

    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        if (other instanceof ICoopPlayer) {
            bombFoeInteraction.interactWith(((ICoopPlayer) other), isCellInteraction);
        } else {
            other.acceptInteraction(bombFoeInteraction, isCellInteraction);
        }
    }

    private class BombFoeInteraction implements ICoopInteractionVisitor {

        ///BombFoe interacts with the player :
        ///If it is in its field of view it follows it and switches to attacking mode
        ///If it is close enough it drops and switched to protection state
        @Override
        public void interactWith(ICoopPlayer player, boolean isCellInteraction) {
            if (state.equals("idle")) {
                state = "attacking";
                setTarget(player);
            }
            if (player.getState().equals("attackSword")) {
                modifyHealthPoints(1);
                System.out.println(healthPoint);
            }
        }
    }
}
