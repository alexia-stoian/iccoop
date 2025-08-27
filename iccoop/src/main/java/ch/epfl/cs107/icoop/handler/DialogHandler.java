package ch.epfl.cs107.icoop.handler;

import ch.epfl.cs107.play.engine.actor.Dialog;

public interface DialogHandler {
    default void publish(Dialog activeDialog){};
}
