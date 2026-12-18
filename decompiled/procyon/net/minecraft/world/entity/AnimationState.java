// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import java.util.function.Consumer;

public class AnimationState
{
    private static final int STOPPED = Integer.MIN_VALUE;
    private int startTick;
    
    public AnimationState() {
        this.startTick = Integer.MIN_VALUE;
    }
    
    public void start(final int tickCount) {
        this.startTick = tickCount;
    }
    
    public void startIfStopped(final int tickCount) {
        if (!this.isStarted()) {
            this.start(tickCount);
        }
    }
    
    public void animateWhen(final boolean condition, final int tickCount) {
        if (condition) {
            this.startIfStopped(tickCount);
        }
        else {
            this.stop();
        }
    }
    
    public void stop() {
        this.startTick = Integer.MIN_VALUE;
    }
    
    public void ifStarted(final Consumer<AnimationState> action) {
        if (this.isStarted()) {
            action.accept(this);
        }
    }
    
    public void fastForward(final int duration, final float speed) {
        if (this.isStarted()) {
            this.startTick -= (int)(duration * speed);
        }
    }
    
    public long getTimeInMillis(final float gameTime) {
        final float f = gameTime - this.startTick;
        return (long)(f * 50.0f);
    }
    
    public boolean isStarted() {
        return this.startTick != Integer.MIN_VALUE;
    }
    
    public void copyFrom(final AnimationState other) {
        this.startTick = other.startTick;
    }
}
