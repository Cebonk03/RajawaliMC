// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public interface BehaviorControl<E extends LivingEntity>
{
    Behavior.Status getStatus();
    
    boolean tryStart(final ServerLevel p0, final E p1, final long p2);
    
    void tickOrStop(final ServerLevel p0, final E p1, final long p2);
    
    void doStop(final ServerLevel p0, final E p1, final long p2);
    
    String debugString();
}
