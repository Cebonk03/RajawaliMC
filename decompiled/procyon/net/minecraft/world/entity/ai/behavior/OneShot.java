// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.LivingEntity;

public abstract class OneShot<E extends LivingEntity> implements BehaviorControl<E>, Trigger<E>
{
    private Behavior.Status status;
    
    public OneShot() {
        this.status = Behavior.Status.STOPPED;
    }
    
    @Override
    public final Behavior.Status getStatus() {
        return this.status;
    }
    
    @Override
    public final boolean tryStart(final ServerLevel level, final E entity, final long gameTime) {
        if (this.trigger(level, entity, gameTime)) {
            this.status = Behavior.Status.RUNNING;
            return true;
        }
        return false;
    }
    
    @Override
    public final void tickOrStop(final ServerLevel level, final E entity, final long gameTime) {
        this.doStop(level, entity, gameTime);
    }
    
    @Override
    public final void doStop(final ServerLevel level, final E entity, final long gameTime) {
        this.status = Behavior.Status.STOPPED;
    }
    
    @Override
    public String debugString() {
        return this.getClass().getSimpleName();
    }
}
