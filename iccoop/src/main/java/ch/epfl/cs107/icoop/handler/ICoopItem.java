package ch.epfl.cs107.icoop.handler;

import ch.epfl.cs107.play.areagame.handler.InventoryItem;
import ch.epfl.cs107.play.engine.actor.Sprite;

public enum ICoopItem implements InventoryItem {
    SWORD("icoop/sword.icon",0),
    FIREKEY("icoop/key_red",0),
    BLUEKEY("icoop/key_blue",0),
    FIRESTAFF("icoop/staff_fire",0),
    WATERSTAFF("icoop/staff_water",0),
    EXPLOSIVE("icoop/explosive",0);

    private final String name;
    private final int pocketId;


    ICoopItem(String name,int pocketId)
    {
        this.name=name;
        this.pocketId=pocketId;

    }
    @Override
    public int getPocketId() {
        return 0;
    }

    @Override
    public String getName() {
        return this.name;
    }
}
