// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.walkers.game_event.GameEventListenerWalker;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3083
{
    private static final int VERSION = 3083;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addWalker(3083, "minecraft:allay", new DataWalkerItemLists(new String[] { "Inventory" }));
        MCTypeRegistry.ENTITY.addWalker(3083, "minecraft:allay", new GameEventListenerWalker());
    }
    
    private V3083() {
    }
}
