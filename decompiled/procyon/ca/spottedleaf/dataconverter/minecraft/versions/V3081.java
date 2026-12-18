// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.game_event.GameEventListenerWalker;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3081
{
    private static final int VERSION = 3081;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addWalker(3081, "minecraft:warden", new GameEventListenerWalker());
    }
    
    private V3081() {
    }
}
