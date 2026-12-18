// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public class DoNothing implements BehaviorControl<LivingEntity>
{
    private final int minDuration;
    private final int maxDuration;
    private Behavior.Status status;
    private long endTimestamp;
    
    public DoNothing(final int minDuration, final int maxDuration) {
        this.status = Behavior.Status.STOPPED;
        this.minDuration = minDuration;
        this.maxDuration = maxDuration;
    }
    
    @Override
    public Behavior.Status getStatus() {
        return this.status;
    }
    
    @Override
    public final boolean tryStart(final ServerLevel level, final LivingEntity entity, final long gameTime) {
        this.status = Behavior.Status.RUNNING;
        final int i = this.minDuration + level.getRandom().nextInt(this.maxDuration + 1 - this.minDuration);
        this.endTimestamp = gameTime + i;
        return true;
    }
    
    @Override
    public final void tickOrStop(final ServerLevel level, final LivingEntity entity, final long gameTime) {
        if (gameTime > this.endTimestamp) {
            this.doStop(level, entity, gameTime);
        }
    }
    
    @Override
    public final void doStop(final ServerLevel level, final LivingEntity entity, final long gameTime) {
        this.status = Behavior.Status.STOPPED;
    }
    
    @Override
    public String debugString() {
        return this.getClass().getSimpleName();
    }
}
