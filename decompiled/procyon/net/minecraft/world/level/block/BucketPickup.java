// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.sounds.SoundEvent;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.LivingEntity;

public interface BucketPickup
{
    ItemStack pickupBlock(final LivingEntity p0, final LevelAccessor p1, final BlockPos p2, final BlockState p3);
    
    Optional<SoundEvent> getPickupSound();
}
