package ch.epfl.cs107.icoop;


import ch.epfl.cs107.icoop.actor.CenterOfMass;
import ch.epfl.cs107.icoop.actor.Door;
import ch.epfl.cs107.icoop.actor.ICoopPlayer;
import ch.epfl.cs107.icoop.area.*;
import ch.epfl.cs107.play.areagame.AreaGame;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.engine.actor.Dialog;
import ch.epfl.cs107.play.io.FileSystem;
import ch.epfl.cs107.play.math.DiscreteCoordinates;
import ch.epfl.cs107.play.math.Orientation;
import ch.epfl.cs107.play.window.Keyboard;
import ch.epfl.cs107.play.window.Window;

import static ch.epfl.cs107.icoop.area.ICoopArea.DEFAULT_SCALE_FACTOR;
import static java.awt.geom.Point2D.distance;


public class ICoop extends AreaGame {
    ///All areas
    private final String[] areas = {"Spawn", "OrbWay", "Maze", "Arena"};
    int areaIndex;
    ///The first player
    private ICoopPlayer redPlayer;
    ///The second player
    private ICoopPlayer bluePlayer;
    ///The center of mass, camera focused on it
    private CenterOfMass centerOfMass;
    ///The displayed dialog
    private Dialog activeDialog;

    /**
     * Add all the ICoop areas
     */
    private void createAreas() {
        addArea(new Spawn());
        addArea(new OrbWay());
        addArea(new Maze());
        addArea(new Arena());
    }

    /**
     * @param window     (Window): display context. Not null
     * @param fileSystem (FileSystem): given file system. Not null
     * @return true if the game begins properly
     */
    @Override
    public boolean begin(Window window, FileSystem fileSystem) {
        activeDialog = new Dialog("welcome");
        if (super.begin(window, fileSystem)) {
            createAreas();
            areaIndex = 0;
            initArea(areas[areaIndex]);
            Area area = setCurrentArea(areas[areaIndex], true);
            area.registerActor(bluePlayer);
            area.registerActor(redPlayer);
            centerOfMass = new CenterOfMass(bluePlayer, redPlayer);
            area.setViewCandidate(centerOfMass);
            return true;
        }
        return false;
    }

    /**
     * Getter for the active dialog
     *
     * @return (Dialog)
     */
    public Dialog getActiveDialog() {
        return activeDialog;
    }

    ///Setter for the active dialog
    public void publish(Dialog activeDialog) {
        this.activeDialog = activeDialog;
    }

    /**
     * If the dialog is active, the area is paused
     * The area resets if one of the characters is not alive anymore
     *
     * @param deltaTime elapsed time since last update, in seconds, non-negative
     */
    @Override
    public void update(float deltaTime) {
        Keyboard kbd = getWindow().getKeyboard();
        if (activeDialog != null) {
            getCurrentArea().requestPause();
            getActiveDialog().draw(getWindow());
            getCurrentArea().draw(getWindow());
            if (kbd.get(KeyBindings.NEXT_DIALOG).isPressed()) {
                activeDialog.update(deltaTime);
            }
            if (activeDialog.isCompleted()) {
                activeDialog = null;
                getCurrentArea().requestResume();
            }
        } else {
            ICoopArea area = (ICoopArea) getCurrentArea();
            area.setCameraScaleFactor(setCameraScaleFactor());
            if (bluePlayer.getWantsToPass()) {
                switchArea(bluePlayer.getDoorToPass());
            }
            if (redPlayer.getWantsToPass()) {
                switchArea(redPlayer.getDoorToPass());
            }
            reset(redPlayer.getHealthPoints() <= 0 || bluePlayer.getHealthPoints() <= 0);
        }
        super.update(deltaTime);
    }

    ///Resets the areas to their states at the beginning
    private void reset(boolean forced) {
        ICoopArea area = (ICoopArea) getCurrentArea();
        Keyboard keyboard = getWindow().getKeyboard();
        if (keyboard.get(KeyBindings.RESET_AREA).isPressed() || forced) {
            getCurrentArea().begin(getWindow(), getFileSystem());
            if (area.getTitle().equals("Spawn")) {
                DiscreteCoordinates coords = new DiscreteCoordinates(14, 6);
                DiscreteCoordinates coords1 = new DiscreteCoordinates(13, 6);
                bluePlayer = new ICoopPlayer(getCurrentArea(), Orientation.DOWN, coords, "icoop/player2", "water", KeyBindings.BLUE_PLAYER_KEY_BINDINGS);
                redPlayer = new ICoopPlayer(getCurrentArea(), Orientation.DOWN, coords1, "icoop/player", "fire", KeyBindings.RED_PLAYER_KEY_BINDINGS);
                bluePlayer.enterArea(getCurrentArea(), coords);
                redPlayer.enterArea(getCurrentArea(), coords1);
            } else if (area.getTitle().equals("Maze")) {

                DiscreteCoordinates coords = new DiscreteCoordinates(3, 39);
                DiscreteCoordinates coords1 = new DiscreteCoordinates(2, 39);
                bluePlayer = new ICoopPlayer(getCurrentArea(), Orientation.DOWN, coords, "icoop/player2", "water", KeyBindings.BLUE_PLAYER_KEY_BINDINGS);
                redPlayer = new ICoopPlayer(getCurrentArea(), Orientation.DOWN, coords1, "icoop/player", "fire", KeyBindings.RED_PLAYER_KEY_BINDINGS);
                bluePlayer.enterArea(getCurrentArea(), coords);
                redPlayer.enterArea(getCurrentArea(), coords1);

            } else if (area.getTitle().equals("Arena")) {
                DiscreteCoordinates coords = new DiscreteCoordinates(4, 5);
                DiscreteCoordinates coords1 = new DiscreteCoordinates(14, 15);
                bluePlayer = new ICoopPlayer(getCurrentArea(), Orientation.DOWN, coords, "icoop/player2", "water", KeyBindings.BLUE_PLAYER_KEY_BINDINGS);
                redPlayer = new ICoopPlayer(getCurrentArea(), Orientation.DOWN, coords1, "icoop/player", "fire", KeyBindings.RED_PLAYER_KEY_BINDINGS);
                bluePlayer.enterArea(getCurrentArea(), coords);
                redPlayer.enterArea(getCurrentArea(), coords1);
            } else {
                DiscreteCoordinates coords = new DiscreteCoordinates(1, 5);
                DiscreteCoordinates coords1 = new DiscreteCoordinates(1, 12);
                bluePlayer = new ICoopPlayer(getCurrentArea(), Orientation.DOWN, coords, "icoop/player2", "water", KeyBindings.BLUE_PLAYER_KEY_BINDINGS);
                redPlayer = new ICoopPlayer(getCurrentArea(), Orientation.DOWN, coords1, "icoop/player", "fire", KeyBindings.RED_PLAYER_KEY_BINDINGS);
                bluePlayer.enterArea(getCurrentArea(), coords);
                redPlayer.enterArea(getCurrentArea(), coords1);
            }

        }
        if (keyboard.get(KeyBindings.RESET_GAME).isPressed()) {
            begin(getWindow(), getFileSystem());
        }
    }

    ///Setter for the camera, returns a float
    private float setCameraScaleFactor() {
        return Math.max(DEFAULT_SCALE_FACTOR, (float) (DEFAULT_SCALE_FACTOR * 0.75 + distance(bluePlayer.getPosition().x, bluePlayer.getPosition().y, redPlayer.getPosition().x, redPlayer.getPosition().y) / 2));
    }

    /**
     * Getter for the title
     *
     * @return (String)
     */
    @Override
    public String getTitle() {
        return "ICoop";
    }

    /**
     * sets the area named `areaKey` as current area in the game ICoop
     * initializes the players
     *
     * @param areaKey (String) title of an area
     */
    private void initArea(String areaKey) {
        ICoopArea area = (ICoopArea) setCurrentArea(areaKey, true);
        DiscreteCoordinates coords = new DiscreteCoordinates(14, 6);
        DiscreteCoordinates coords1 = new DiscreteCoordinates(13, 6);

        bluePlayer = new ICoopPlayer(area, Orientation.DOWN, coords, "icoop/player2", "water", KeyBindings.BLUE_PLAYER_KEY_BINDINGS);
        redPlayer = new ICoopPlayer(area, Orientation.DOWN, coords1, "icoop/player", "fire", KeyBindings.RED_PLAYER_KEY_BINDINGS);
        bluePlayer.enterArea(area, coords);
        redPlayer.enterArea(area, coords1);
    }

    /**
     * switches from one area to the other
     * the player is not healed when moving to a new area
     */
    private void switchArea(Door door) {
        bluePlayer.leaveArea();
        redPlayer.leaveArea();
        ICoopArea currentArea = (ICoopArea) setCurrentArea(door.getDestinationArea(), false);
        bluePlayer.enterArea(currentArea, door.getPlayerEnterDestination().get(1));
        redPlayer.enterArea(currentArea, door.getPlayerEnterDestination().get(0));
        centerOfMass = new CenterOfMass(bluePlayer, redPlayer);
        super.getCurrentArea().setViewCandidate(centerOfMass);
        currentArea.setViewCandidate(centerOfMass);
    }

}


