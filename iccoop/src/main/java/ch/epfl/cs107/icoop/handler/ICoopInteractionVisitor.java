package ch.epfl.cs107.icoop.handler;

import ch.epfl.cs107.icoop.ICoopBehavior.ICoopCell;
import ch.epfl.cs107.icoop.actor.*;
import ch.epfl.cs107.icoop.actor.unstoppable.WaterFireOrbs;
import ch.epfl.cs107.play.areagame.handler.AreaInteractionVisitor;

/**
 * InteractionVisitor for the ICoop entities
 */

public interface ICoopInteractionVisitor extends AreaInteractionVisitor {
    /// Add Interaction method with all non Abstract Interactable

    default void interactWith(Door door, boolean isCellInteraction){}
    default void interactWith(ICoopPlayer ICoopPlayer, boolean isCellInteraction){}
    default void interactWith(Explosive explosive, boolean isCellInteraction){}
    default void interactWith(ICoopCell ICoopCell, boolean isCellInteraction){};
    default void interactWith(Rock rock, boolean isCellInteraction){};
    default void interactWith(Orb orb, boolean isCellInteraction){};
    default void interactWith(Heart heart, boolean isCellInteraction){};
    default void interactWith(ElementalWall elementalWall, boolean isCellInteraction){};
    default void interactWith(PressurePlate pressurePlate, boolean isCellInteraction){};
    default void interactWith(BombFoe bombFoe, boolean isCellInteraction){};
    default void interactWith(HellSkull hellSkull, boolean isCellInteraction){};
    default void interactWith(Enemy enemy, boolean isCellInteraction){};
    default void interactWith(Teleporter teleporter, boolean isCellInteraction){};
    default void interactWith(ManorDoor manorDoor, boolean isCellInteraction){};
    default void interactWith(Lever leve,boolean isCellInteraction){};
    default void interactWith(WaterFireOrbs waterFireOrbs, boolean isCellInteraction){};
    default void interactWith(Grass grass, boolean isCellInteraction){};

}
