// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3325
{
    private static final int VERSION = 3325;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addWalker(3325, "minecraft:item_display", new DataWalkerItems(new String[] { "item" }));
        MCTypeRegistry.ENTITY.addWalker(3325, "minecraft:block_display", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.BLOCK_STATE, new String[] { "block_state" }));
        MCTypeRegistry.ENTITY.addWalker(3325, "minecraft:text_display", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.TEXT_COMPONENT, new String[] { "text" }));
    }
    
    private V3325() {
    }
}
