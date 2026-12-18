/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.util;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.LevelStem;

public final class CraftDimensionUtil {
    private static transient /* synthetic */ String ihXHkDAvuP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftDimensionUtil() {
    }

    public static ResourceKey<Level> getMainDimensionKey(Level world) {
        ResourceKey<LevelStem> typeKey = world.getTypeKey();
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

