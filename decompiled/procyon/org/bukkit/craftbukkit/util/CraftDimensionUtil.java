// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class CraftDimensionUtil
{
    private CraftDimensionUtil() {
    }
    
    public static ResourceKey<Level> getMainDimensionKey(final Level world) {
        final ResourceKey<LevelStem> typeKey = world.getTypeKey();
        if (typeKey == LevelStem.OVERWORLD) {
            return Level.OVERWORLD;
        }
        if (typeKey == LevelStem.NETHER) {
            return Level.NETHER;
        }
        if (typeKey == LevelStem.END) {
            return Level.END;
        }
        return world.dimension();
    }
}
