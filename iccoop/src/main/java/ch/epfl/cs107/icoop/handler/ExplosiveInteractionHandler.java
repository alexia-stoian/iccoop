package ch.epfl.cs107.icoop.handler;

import ch.epfl.cs107.icoop.actor.Door;
import ch.epfl.cs107.icoop.actor.Explosive;
import ch.epfl.cs107.icoop.actor.ICoopPlayer;
import ch.epfl.cs107.icoop.actor.Rock;
import ch.epfl.cs107.play.areagame.actor.Interactable;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;

public interface ExplosiveInteractionHandler extends AreaInteractionVisitor {

    default void interactWith(Rock rock, boolean isCellInteraction){}
    default void interactWith(Explosive explosive, boolean isCellInteraction){}


}
