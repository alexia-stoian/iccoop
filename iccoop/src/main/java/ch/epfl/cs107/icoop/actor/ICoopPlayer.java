package ch.epfl.cs107.icoop.actor;

import ch.epfl.cs107.icoop.KeyBindings;
import ch.epfl.cs107.icoop.actor.unstoppable.WaterFireOrbs;
import ch.epfl.cs107.icoop.area.Arena;
import ch.epfl.cs107.icoop.area.Maze;
import ch.epfl.cs107.icoop.area.OrbWay;
import ch.epfl.cs107.icoop.area.Spawn;
import ch.epfl.cs107.icoop.handler.ICoopInteractionVisitor;
import ch.epfl.cs107.icoop.handler.ICoopInventory;
import ch.epfl.cs107.icoop.handler.ICoopItem;
import ch.epfl.cs107.icoop.handler.ICoopPlayerStatusGUI;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.actor.Interactor;
import ch.epfl.cs107.play.areagame.actor.MovableAreaEntity;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;
import ch.epfl.cs107.play.engine.actor.Dialog;
import ch.epfl.cs107.play.engine.actor.OrientedAnimation;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.math.Transform;
import ch.epfl.cs107.play.math.Vector;
import ch.epfl.cs107.play.signal.logic.Logic;
import ch.epfl.cs107.play.window.Button;
import ch.epfl.cs107.play.window.Canvas;
import ch.epfl.cs107.play.window.Keyboard;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static ch.epfl.cs107.icoop.handler.ICoopItem.*;
import static ch.epfl.cs107.play.math.Orientation.*;

/**
 * A ICoopPlayer is a player for the ICoop game.
 * It can get damaged, get healed, move from an area to another and collect items
 */
public final class ICoopPlayer extends MovableAreaEntity implements ElementalEntity, Interactor {
    private final static int MOVE_DURATION = 8;
    private final static int MOVE_FASTER_DURATION = 2;
    ///Different states can have different animations
    private final static int SWORD_ANIMATION_DURATION = 2;
    final int ANIMATION_DURATION = 4;
    ///Time it can spend it immune state
    private final int IMMUNE_TIME = 24;
    ///Maximum of health points each player has
    private final int MAX_LIFE = 5;
    private final Orientation[] ordersSword = {DOWN, UP, RIGHT, LEFT};
    private final Orientation[] orders = {DOWN, RIGHT, UP, LEFT};
    private final Vector anchor = new Vector(0, 0);
    ///Each player has a sprite
    private final String spriteName;
    private final Health healthBar;
    ///Each player serves an element
    private final String element;
    private final ICoopPlayerStatusGUI iCoopPlayerStatusGUI;
    ///Each player has an inventory
    ICoopInventory iCoopInventory;
    ///Number of health points
    private int healthPoints;
    private int immuneTime = IMMUNE_TIME;
    ///Used to check if player is immune
    private boolean isImmune = false;
    ///Each player has a keyboard
    private Keyboard keyboard;
    private KeyBindings.PlayerKeyBindings keys;
    private ICoopItem selectedItem;
    private Orientation orientationPlayer;
    private OrientedAnimation OrintAnim;
    ///Used for interactions with doors
    private boolean wantsToPass;
    private Door doorToPass;
    ///Different states of the player
    private String state;
    ///The type of damage eachplayer is immune to
    private boolean isImmuneFireDamage = false;
    private boolean isImmuneWaterDamage = false;
    ///Handler for interactions
    private ICoopPlayerInteractionHandler iCoopPlayerInteractionHandler = new ICoopPlayerInteractionHandler();


    /**
     * @param owner       (Area) area to which the player belong
     * @param orientation (Orientation) the initial orientation of the player
     * @param coordinates (DiscreteCoordinates) the initial position in the grid
     * @param spriteName  (String) name of the sprite used as graphical representation
     * @param element     (String) the natural element(fire or water) of the player
     * @param keys        (KeyBindings.PlayerKeyBindings)the specific set of keys used to control the player
     */
    public ICoopPlayer(Area owner, Orientation orientation, DiscreteCoordinates coordinates, String spriteName, String element, KeyBindings.PlayerKeyBindings keys) {
        super(owner, orientation, coordinates);
        this.healthBar = new Health(this, Transform.I.translated(0, 1.75f), MAX_LIFE, true);
        this.element = element;
        this.healthPoints = MAX_LIFE;
        orientationPlayer = orientation;
        this.keys = keys;
        this.iCoopInventory = new ICoopInventory("pocket1");
        this.iCoopInventory.addPocketItem(SWORD, 1);
        selectedItem = SWORD;
        this.iCoopInventory.addPocketItem(ICoopItem.EXPLOSIVE, 1);
        this.iCoopInventory.addPocketItem(ICoopItem.EXPLOSIVE, 1);
        this.spriteName = spriteName;
        state = "idle";
        OrintAnim = new OrientedAnimation(spriteName, ANIMATION_DURATION, this, anchor, orders, 4, 1, 2, 16, 32, true);
        resetMotion();

        this.iCoopInventory.setOwner(this);
        if (Objects.equals(element, "water")) {
            iCoopPlayerStatusGUI = new ICoopPlayerStatusGUI(this, false);
        } else {
            iCoopPlayerStatusGUI = new ICoopPlayerStatusGUI(this, true);
        }
        iCoopPlayerStatusGUI.drawItem(selectedItem.getName());

        iCoopPlayerInteractionHandler = new ICoopPlayerInteractionHandler();
    }

    /**
     * @return the element of the player
     */
    public String element() {
        return element;
    }

    /**
     * @return the state of the player
     */
    public String getState() {
        return state;
    }

    /**
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        if (Objects.equals(element, "water")) {
            keys = KeyBindings.BLUE_PLAYER_KEY_BINDINGS;
        } else {
            keys = KeyBindings.RED_PLAYER_KEY_BINDINGS;
        }
        //if the game is not pause, the player can move
        if (!getOwnerArea().isPaused()) {
            keyboard = getOwnerArea().getKeyboard();
            moveIfPressed(LEFT, keyboard.get(keys.left()));
            moveIfPressed(UP, keyboard.get(keys.up()));
            moveIfPressed(RIGHT, keyboard.get(keys.right()));
            moveIfPressed(DOWN, keyboard.get(keys.down()));
            boolean next = false;
            // Switch between items in the inventory
            if (keyboard.get(keys.switchItem()).isPressed()) {
                for (ICoopItem item : ICoopItem.values()) {
                    if (iCoopInventory.contains(item)) {
                        if (next) {
                            selectedItem = item;
                            next = false;
                            break;
                        }
                        if (item == selectedItem) {
                            next = true;
                        }
                    }
                }
                if (next) {
                    selectedItem = SWORD;
                }
                iCoopPlayerStatusGUI.drawItem(selectedItem.getName());
            }
            //Use the selected item from Inventory
            if (keyboard.get(keys.useItem()).isPressed()) {
                Explosive explosive;
                if (selectedItem == EXPLOSIVE) {
                    OrintAnim = new OrientedAnimation(spriteName, ANIMATION_DURATION, this, anchor, orders, 4, 1, 2, 16, 32, true);
                    iCoopInventory.removePocketItem(selectedItem, 1);

                    if (orientationPlayer == UP) {
                        explosive = new Explosive(getOwnerArea(), orientationPlayer, new DiscreteCoordinates((int) getPosition().x, (int) getPosition().y + 1), "icoop/explosive");
                        getOwnerArea().registerActor(explosive);
                        explosive.explode();
                    } else if (orientationPlayer == DOWN) {
                        explosive = new Explosive(getOwnerArea(), orientationPlayer, new DiscreteCoordinates((int) getPosition().x, (int) getPosition().y - 1), "icoop/explosive");
                        getOwnerArea().registerActor(explosive);
                        explosive.explode();
                    } else if (orientationPlayer == LEFT) {
                        explosive = new Explosive(getOwnerArea(), orientationPlayer, new DiscreteCoordinates((int) getPosition().x - 1, (int) getPosition().y), "icoop/explosive");
                        getOwnerArea().registerActor(explosive);
                        explosive.explode();
                    } else {
                        explosive = new Explosive(getOwnerArea(), orientationPlayer, new DiscreteCoordinates((int) getPosition().x + 1, (int) getPosition().y), "icoop/explosive");
                        getOwnerArea().registerActor(explosive);
                        explosive.explode();
                    }
                } else if (selectedItem == FIRESTAFF) {
                    OrintAnim = new OrientedAnimation("icoop/player.staff_fire", SWORD_ANIMATION_DURATION, this, new Vector(-.5f, 0), ordersSword, 4, 2, 2, 32, 32);
                    WaterFireOrbs orb = new WaterFireOrbs(getOwnerArea(), orientationPlayer, getFieldOfViewCells().getFirst(), 1, 10, "fire");
                    getOwnerArea().registerActor(orb);
                    state = "attackSword";


                    OrintAnim.update(deltaTime);

                } else if (selectedItem == WATERSTAFF) {
                    OrintAnim = new OrientedAnimation("icoop/player2.staff_water", SWORD_ANIMATION_DURATION, this, new Vector(-.5f, 0), ordersSword, 4, 2, 2, 32, 32);
                    WaterFireOrbs orb = new WaterFireOrbs(getOwnerArea(), orientationPlayer, getFieldOfViewCells().getFirst(), 1, 10, "water");
                    getOwnerArea().registerActor(orb);
                    state = "attackSword";

                    OrintAnim.update(deltaTime);

                } else if (selectedItem == SWORD) {
                    if (Objects.equals(element, "water")) {
                        OrintAnim = new OrientedAnimation("icoop/player2.sword", SWORD_ANIMATION_DURATION, this, new Vector(-.5f, 0), ordersSword, 4, 2, 2, 32, 32);
                    } else {
                        OrintAnim = new OrientedAnimation("icoop/player.sword", SWORD_ANIMATION_DURATION, this, new Vector(-.5f, 0), ordersSword, 4, 2, 2, 32, 32);
                    }
                    state = "attackSword";
                    OrintAnim.update(deltaTime);
                }
                if (!iCoopInventory.contains(selectedItem)) {
                    selectedItem = SWORD;
                    iCoopPlayerStatusGUI.drawItem(selectedItem.getName());
                }
            }
            if (((selectedItem == SWORD) || (selectedItem == WATERSTAFF) || (selectedItem == FIRESTAFF)) && OrintAnim.isCompleted()) {
                state = "idle";
                OrintAnim = new OrientedAnimation(spriteName, ANIMATION_DURATION, this, anchor, orders, 4, 1, 2, 16, 32, true);
            }
            OrintAnim.update(deltaTime);
        }
        super.update(deltaTime);
        //Elapse the immune type
        if (isImmune) {
            immuneTime -= deltaTime;
            if (immuneTime <= 0) {
                immuneTime = IMMUNE_TIME;
                isImmune = false;
            }
        }
        if (isDisplacementOccurs() || state.equals("attackSword")) {
            OrintAnim.update(deltaTime);
        } else {
            OrintAnim.reset();
        }
    }

    /**
     * Renders itself on specified canvas, as well as the respective health bar
     *
     * @param canvas target, not null
     */
    @Override
    public void draw(Canvas canvas) {
        iCoopPlayerStatusGUI.draw(canvas);
        if (isImmune) {
            if (immuneTime % 3 == 0) {
                OrintAnim.draw(canvas);
                healthBar.draw(canvas);

            } else {
                OrintAnim.reset();
            }
        } else {
            OrintAnim.draw(canvas);
            healthBar.draw(canvas);
        }
        healthBar.draw(canvas);
    }

    /**
     * Getter for the health points
     *
     * @return (int)
     */
    public int getHealthPoints() {
        return healthPoints;
    }

    ///Modifies the number of health point according to the player's immunity
    public void modifyHealthPoints(int amount) {
        if (amount <= 0) {
            healthPoints -= amount;
            healthPoints = Math.min(healthPoints, MAX_LIFE);
            healthBar.increase(-amount);
        } else if (!isImmune) {
            healthPoints -= amount;
            healthBar.decrease(amount);
            isImmune = true;
        }
    }


    @Override
    public boolean takeCellSpace() {
        return true;
    }

    @Override
    public List<DiscreteCoordinates> getFieldOfViewCells() {
        return Collections.singletonList(getCurrentMainCellCoordinates().jump(getOrientation().toVector()));
    }

    @Override
    public boolean isCellInteractable() {
        return true;
    }

    @Override
    public boolean isViewInteractable() {
        return true;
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

    ///Capable of accepting interactions
    @Override
    public void acceptInteraction(AreaInteractionVisitor v, boolean isCellInteraction) {
        ((ICoopInteractionVisitor) v).interactWith(this, isCellInteraction);
    }

    /**
     * Orientate and Move this player in the given orientation if the given button is down
     *
     * @param orientation (Orientation): given orientation, not null
     * @param b           (Button): button corresponding to the given orientation, not null
     */
    private void moveIfPressed(Orientation orientation, Button b) {
        if (b.isDown()) {
            orientationPlayer = orientation;
            if (!isDisplacementOccurs()) {
                orientate(orientation);
                Keyboard keyboard = getOwnerArea().getKeyboard();
                if (keyboard.get(KeyBindings.MOVE_FASTER).isDown()) {
                    move(MOVE_FASTER_DURATION);
                } else {
                    move(MOVE_DURATION);
                }
            }
        }
    }

    /**
     * Leave an area by unregistering this player
     */
    public void leaveArea() {
        getOwnerArea().unregisterActor(this);
    }

    /**
     * makes the player entering a given area
     *
     * @param area     (Area):  the area to be entered, not null
     * @param position (DiscreteCoordinates): initial position in the entered area, not null
     */
    public void enterArea(Area area, DiscreteCoordinates position) {
        area.registerActor(this);
        area.setViewCandidate(this);
        setOwnerArea(area);
        wantsToPass = false;
        setCurrentPosition(position.toVector());
        resetMotion();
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
     * Getter for the element
     *
     * @return (String)
     */
    public String getElement() {
        return this.element;
    }

    ///Capable of commencing interactions
    @Override
    public void interactWith(Interactable other, boolean isCellInteraction) {
        other.acceptInteraction(iCoopPlayerInteractionHandler, isCellInteraction);
    }

    /**
     * Getter for if the player wants to pass
     *
     * @return (boolean)
     */
    public boolean getWantsToPass() {
        return wantsToPass;
    }

    /**
     * Getter for the door it wants to pass through
     *
     * @return (Door)
     */
    public Door getDoorToPass() {
        return doorToPass;
    }

    /**
     * Getter for the immunity to fire damage
     *
     * @return (boolean)
     */
    public boolean isImmuneFireDamage() {
        return isImmuneFireDamage;
    }

    /**
     * Getter for the immunity to water damage
     *
     * @return (boolean)
     */
    public boolean isImmuneWaterDamage() {
        return isImmuneWaterDamage;
    }


    private class ICoopPlayerInteractionHandler implements ICoopInteractionVisitor {
        ///If the door is on, the player gets to pass through it
        public void interactWith(Door door, boolean isCellInteraction) {
            if (door.isOn()) {
                wantsToPass = true;
                doorToPass = door;
            }
        }

        ///If the teleporter is on, the player gets to pass through it
        public void interactWith(Teleporter teleporter, boolean isCellInteraction) {
            if (teleporter.isOn()) {
                wantsToPass = true;
                doorToPass = teleporter;
            }
        }

        ///If the explosive is used by the player, it explodes
        public void interactWith(Explosive explosiveGiven, boolean isCellInteraction) {
            if (!isCellInteraction && keyboard.get(keys.useItem()).isPressed()) {
                explosiveGiven.explode();
            }
        }

        ///Each heart restores one health point
        public void interactWith(Heart heart, boolean isCellInteraction) {
            if (isCellInteraction) {
                modifyHealthPoints(-1);
                heart.unregisterHeart();
            }
        }

        ///If the orb and player are of the same element, the orb is collected
        /// The challenge of OrbWay is completed
        public void interactWith(Orb orb, boolean isCellInteraction) {
            orb.modifyTrueDisplayDialog();
            if (Objects.equals(orb.element(), getElement())) {
                if (Objects.equals(orb.element(), "water")) {
                    isImmuneWaterDamage = true;
                    orb.challengeOrbway();
                } else {
                    isImmuneFireDamage = true;
                    orb.challengeOrbway();
                }
            }
        }

        ///The interaction displays the needed dialog for the state of the game
        public void interactWith(ManorDoor manorDoor, boolean isCellInteraction) {
            if (isDisplacementOccurs()) {
                if (Arena.getSignalArena().isOn() && Maze.getSignalMaze().isOn() && OrbWay.getSignalOrbway().isOn()) {
                    Spawn.setSignalSpawn(Logic.TRUE);
                }
            }
            if (isDisplacementOccurs()) {
                if (!manorDoor.getSignal()) {
                    manorDoor.setDialogue(new Dialog("key_required"));
                }
                if (manorDoor.getSignal()) {
                    manorDoor.setDialogue(new Dialog("victory"));
                }
            }
        }

        ///If stepped on, it gets activated
        public void interactWith(PressurePlate pressurePlate, boolean isCellInteraction) {
            if (isCellInteraction) {
                pressurePlate.turnSignalOn();
            }
        }

        ///The lever gets activated/deactivated
        public void interactWith(Lever lever, boolean isCellInteraction) {
            if (isDisplacementOccurs()) {
                if (lever.isOn()) {
                    lever.turnSignalOff();
                } else {
                    lever.turnSignalOn();
                }
            }
        }

        ///It modifies the health points of enemies it interacts to
        public void interactWith(Enemy enemy, boolean isCellInteraction) {
            if (!isCellInteraction && state.equals("attackSword")) {
                enemy.modifyHealthPoints(1);
            }
            if (enemy instanceof HellSkull) {
                modifyHealthPoints(1);
            }
        }

        public void interactWith(Grass grass, boolean isCellInteraction) {
            if (isCellInteraction) {
                grass.cutGrassAnimation();
            }
        }


    }

}

