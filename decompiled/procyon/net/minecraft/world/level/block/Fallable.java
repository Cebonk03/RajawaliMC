// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface Fallable
{
    default void onLand(final Level level, final BlockPos pos, final BlockState state, final BlockState replaceableState, final FallingBlockEntity fallingBlock) {
    }
    
    default void onBrokenAfterFall(final Level level, final BlockPos pos, final FallingBlockEntity fallingBlock) {
    }
    
    default DamageSource getFallDamageSource(final Entity entity) {
        return entity.damageSources().fallingBlock(entity);
    }
}
