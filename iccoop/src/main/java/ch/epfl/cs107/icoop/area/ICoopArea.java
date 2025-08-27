package ch.epfl.cs107.icoop.area;

import ch.epfl.cs107.icoop.ICoopBehavior;
import ch.epfl.cs107.play.areagame.area.Area;
import ch.epfl.cs107.play.io.FileSystem;
import ch.epfl.cs107.play.window.Window;

/**
 * Base class for all the areas of ICoopArea
 */
public abstract class ICoopArea extends Area {

    public final static float DEFAULT_SCALE_FACTOR = 13.f;
    private float cameraScaleFactor = DEFAULT_SCALE_FACTOR;
    private ICoopBehavior behavior;

    /**
     * Area specific callback to initialise the instance
     */
    protected abstract void createArea();

    /**
     * Callback to initialise the instance of the area
     *
     * @param window     (Window): display context. Not null
     * @param fileSystem (FileSystem): given file system. Not null
     * @return true if the area is instantiated correctly, false otherwise
     */
    @Override
    public boolean begin(Window window, FileSystem fileSystem) {
        if (super.begin(window, fileSystem)) {
            this.behavior = new ICoopBehavior(window, getTitle());
            setBehavior(new ICoopBehavior(window, getTitle()));
            createArea();
            return true;
        }
        return false;
    }

    /**
     * Getter for ICoop's behavior
     *
     * @return behavior
     */
    public ICoopBehavior getBehavior() {
        return behavior;
    }

    /**
     * Getter for ICoop's scale factor
     *
     * @return Scale factor in both the x-direction and the y-direction
     */

    @Override
    public final float getCameraScaleFactor() {
        return cameraScaleFactor;
    }

    public void setCameraScaleFactor(float cameraScaleFactor) {
        this.cameraScaleFactor = cameraScaleFactor;
    }

    @Override
    public boolean isViewCentered() {
        return true;
    }

}
