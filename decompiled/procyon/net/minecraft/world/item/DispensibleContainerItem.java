// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;

public interface DispensibleContainerItem
{
    default void checkExtraContent(final LivingEntity entity, final Level level, final ItemStack stack, final BlockPos pos) {
    }
    
    boolean emptyContents(final LivingEntity p0, final Level p1, final BlockPos p2, final BlockHitResult p3);
}
