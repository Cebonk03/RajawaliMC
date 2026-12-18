// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4070
{
    private static final int VERSION = 4070;
    
    private static void registerChestBoat(final String id) {
        MCTypeRegistry.ENTITY.addWalker(4070, id, new DataWalkerItemLists(new String[] { "Items" }));
    }
    
    public static void register() {
        registerChestBoat("minecraft:pale_oak_chest_boat");
    }
    
    private V4070() {
    }
}
