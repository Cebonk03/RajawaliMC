/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit;

import net.minecraft.world.level.levelgen.Heightmap;
import org.bukkit.HeightMap;

public final class CraftHeightMap {
    private static transient /* synthetic */ String UxwNuXlqtq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftHeightMap() {
    }

    public static Heightmap.Types toNMS(HeightMap bukkitHeightMap) {
        return switch (bukkitHeightMap) {
            default -> throw new MatchException(null, null);
            case HeightMap.MOTION_BLOCKING_NO_LEAVES -> Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
            case HeightMap.OCEAN_FLOOR -> Heightmap.Types.OCEAN_FLOOR;
            case HeightMap.OCEAN_FLOOR_WG -> Heightmap.Types.OCEAN_FLOOR_WG;
            case HeightMap.WORLD_SURFACE -> Heightmap.Types.WORLD_SURFACE;
            case HeightMap.WORLD_SURFACE_WG -> Heightmap.Types.WORLD_SURFACE_WG;
            case HeightMap.MOTION_BLOCKING -> Heightmap.Types.MOTION_BLOCKING;
        };
    }

    public static HeightMap fromNMS(Heightmap.Types nmsHeightMapType) {
        return switch (nmsHeightMapType) {
            default -> throw new MatchException(null, null);
            case Heightmap.Types.WORLD_SURFACE_WG -> HeightMap.WORLD_SURFACE_WG;
            case Heightmap.Types.WORLD_SURFACE -> HeightMap.WORLD_SURFACE;
            case Heightmap.Types.OCEAN_FLOOR_WG -> HeightMap.OCEAN_FLOOR_WG;
            case Heightmap.Types.OCEAN_FLOOR -> HeightMap.OCEAN_FLOOR;
            case Heightmap.Types.MOTION_BLOCKING_NO_LEAVES -> HeightMap.MOTION_BLOCKING_NO_LEAVES;
            case Heightmap.Types.MOTION_BLOCKING -> HeightMap.MOTION_BLOCKING;
        };
    }
}

