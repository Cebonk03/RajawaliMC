// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.game_event.GameEventListenerWalker;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2684
{
    private static final int VERSION = 2684;
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(2684, "minecraft:sculk_sensor", new GameEventListenerWalker());
    }
    
    private V2684() {
    }
}
