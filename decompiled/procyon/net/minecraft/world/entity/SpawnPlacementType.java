// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;

public interface SpawnPlacementType
{
    boolean isSpawnPositionOk(final LevelReader p0, final BlockPos p1, final EntityType<?> p2);
    
    default BlockPos adjustSpawnPosition(final LevelReader level, final BlockPos pos) {
        return pos;
    }
}
