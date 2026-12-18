// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;

public interface Portal
{
    default int getPortalTransitionTime(final ServerLevel level, final Entity entity) {
        return 0;
    }
    
    TeleportTransition getPortalDestination(final ServerLevel p0, final Entity p1, final BlockPos p2);
    
    default Transition getLocalTransition() {
        return Transition.NONE;
    }
    
    public enum Transition
    {
        CONFUSION, 
        NONE;
    }
}
