// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import net.minecraft.world.level.levelgen.Heightmap;
import org.bukkit.HeightMap;

public final class CraftHeightMap
{
    private CraftHeightMap() {
    }
    
    public static Heightmap.Types toNMS(final HeightMap bukkitHeightMap) {
        return switch (bukkitHeightMap) {
            default -> throw new MatchException(null, null);
            case MOTION_BLOCKING_NO_LEAVES -> Heightmap.Types.MOTION_BLOCKING_NO_LEAVES;
            case OCEAN_FLOOR -> Heightmap.Types.OCEAN_FLOOR;
            case OCEAN_FLOOR_WG -> Heightmap.Types.OCEAN_FLOOR_WG;
            case WORLD_SURFACE -> Heightmap.Types.WORLD_SURFACE;
            case WORLD_SURFACE_WG -> Heightmap.Types.WORLD_SURFACE_WG;
            case MOTION_BLOCKING -> Heightmap.Types.MOTION_BLOCKING;
        };
    }
    
    public static HeightMap fromNMS(final Heightmap.Types nmsHeightMapType) {
        return switch (nmsHeightMapType) {
            default -> throw new MatchException(null, null);
            case WORLD_SURFACE_WG -> HeightMap.WORLD_SURFACE_WG;
            case WORLD_SURFACE -> HeightMap.WORLD_SURFACE;
            case OCEAN_FLOOR_WG -> HeightMap.OCEAN_FLOOR_WG;
            case OCEAN_FLOOR -> HeightMap.OCEAN_FLOOR;
            case MOTION_BLOCKING_NO_LEAVES -> HeightMap.MOTION_BLOCKING_NO_LEAVES;
            case MOTION_BLOCKING -> HeightMap.MOTION_BLOCKING;
        };
    }
}
