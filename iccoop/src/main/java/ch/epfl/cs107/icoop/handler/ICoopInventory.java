package ch.epfl.cs107.icoop.handler;

import ch.epfl.cs107.icoop.actor.ICoopPlayer;
import ch.epfl.cs107.play.areagame.handler.Inventory;

public class ICoopInventory extends Inventory {
    private ICoopItem[] items;
    private ICoopPlayer owner;
    public ICoopInventory(String pocketName)
    {
        super(pocketName);
    }
    public void setOwner(ICoopPlayer player)
    {
        this.owner=player;
    }

}
