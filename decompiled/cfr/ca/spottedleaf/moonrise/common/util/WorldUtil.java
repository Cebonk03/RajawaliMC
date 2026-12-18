/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.common.util;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;

public final class WorldUtil {
    private static transient /* synthetic */ String rWMMfEBWsu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static int getMaxSection(LevelHeightAccessor world) {
        return world.getMaxSectionY();
    }

    public static int getMaxSection(Level world) {
        return world.getMaxSectionY();
    }

    public static int getMinSection(LevelHeightAccessor world) {
        return world.getMinSectionY();
    }

    public static int getMinSection(Level world) {
        return world.getMinSectionY();
    }

    public static int getMaxLightSection(LevelHeightAccessor world) {
        return WorldUtil.getMaxSection(world) + 1;
    }

    public static int getMinLightSection(LevelHeightAccessor world) {
        return WorldUtil.getMinSection(world) - 1;
    }

    public static int getTotalSections(LevelHeightAccessor world) {
        return WorldUtil.getMaxSection(world) - WorldUtil.getMinSection(world) + 1;
    }

    public static int getTotalLightSections(LevelHeightAccessor world) {
        return WorldUtil.getMaxLightSection(world) - WorldUtil.getMinLightSection(world) + 1;
    }

    public static int getMinBlockY(LevelHeightAccessor world) {
        return WorldUtil.getMinSection(world) << 4;
    }

    public static int getMaxBlockY(LevelHeightAccessor world) {
        return WorldUtil.getMaxSection(world) << 4 | 0xF;
    }

    public static String getWorldName(Level world) {
        if (world == null) {
            return "null world";
        }
        return world.getWorld().getName();
    }

    private WorldUtil() {
        throw new RuntimeException();
    }
}

