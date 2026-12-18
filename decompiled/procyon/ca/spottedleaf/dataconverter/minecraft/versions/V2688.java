// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2688
{
    private static final int VERSION = 2688;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addWalker(2688, "minecraft:glow_item_frame", new DataWalkerItems(new String[] { "Item" }));
    }
    
    private V2688() {
    }
}
