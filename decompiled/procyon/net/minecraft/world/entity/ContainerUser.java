// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;

public interface ContainerUser
{
    boolean hasContainerOpen(final ContainerOpenersCounter p0, final BlockPos p1);
    
    double getContainerInteractionRange();
    
    default LivingEntity getLivingEntity() {
        if (this instanceof final LivingEntity livingEntity) {
            return livingEntity;
        }
        throw new IllegalStateException("A container user must be a LivingEntity");
    }
}
