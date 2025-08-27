package ch.epfl.cs107.icoop.handler;

import ch.epfl.cs107.icoop.actor.ICoopPlayer;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;

public interface BombFoeInteractionHandler extends ICoopInteractionVisitor {

    default void interactWith(ICoopPlayer player, boolean isCellInteraction){}
    default void interactWith(Interactable player, boolean isCellInteraction){}
}
