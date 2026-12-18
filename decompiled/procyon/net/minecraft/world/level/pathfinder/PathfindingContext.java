// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.pathfinder;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.CollisionGetter;

public class PathfindingContext
{
    private final CollisionGetter level;
    private final PathTypeCache cache;
    private final BlockPos mobPosition;
    private final BlockPos.MutableBlockPos mutablePos;
    
    public PathfindingContext(final CollisionGetter level, final Mob mob) {
        this.mutablePos = new BlockPos.MutableBlockPos();
        this.level = level;
        Label_0062: {
            if (!UniverseConfig.enableAsynchronousPathfinding) {
                final Level level2 = mob.level();
                if (level2 instanceof final ServerLevel serverLevel) {
                    this.cache = serverLevel.getPathTypeCache();
                    break Label_0062;
                }
            }
            this.cache = null;
        }
        this.mobPosition = mob.blockPosition();
    }
    
    public PathType getPathTypeFromState(final int x, final int y, final int z) {
        final BlockPos blockPos = this.mutablePos.set(x, y, z);
        return (this.cache == null) ? WalkNodeEvaluator.getPathTypeFromState(this.level, blockPos) : this.cache.getOrCompute(this.level, blockPos);
    }
    
    public BlockState getBlockState(final BlockPos pos) {
        return this.level.getBlockState(pos);
    }
    
    public CollisionGetter level() {
        return this.level;
    }
    
    public BlockPos mobPosition() {
        return this.mobPosition;
    }
}
