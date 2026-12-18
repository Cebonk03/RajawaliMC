// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

public interface LevelWriter
{
    boolean setBlock(final BlockPos p0, final BlockState p1, @Block.UpdateFlags final int p2, final int p3);
    
    default boolean setBlock(final BlockPos pos, final BlockState state, @Block.UpdateFlags final int flags) {
        return this.setBlock(pos, state, flags, 512);
    }
    
    boolean removeBlock(final BlockPos p0, final boolean p1);
    
    default boolean destroyBlock(final BlockPos pos, final boolean dropBlock) {
        return this.destroyBlock(pos, dropBlock, null);
    }
    
    default boolean destroyBlock(final BlockPos pos, final boolean dropBlock, final Entity entity) {
        return this.destroyBlock(pos, dropBlock, entity, 512);
    }
    
    boolean destroyBlock(final BlockPos p0, final boolean p1, final Entity p2, final int p3);
    
    default boolean addFreshEntity(final Entity entity) {
        return false;
    }
    
    default boolean addFreshEntity(final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        return false;
    }
}
