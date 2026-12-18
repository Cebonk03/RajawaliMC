// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import ca.spottedleaf.moonrise.common.set.OptimizedSmallEnumSet;
import java.util.EnumSet;

public class WrappedGoal extends Goal
{
    public final Goal goal;
    private final int priority;
    private boolean isRunning;
    
    public WrappedGoal(final int priority, final Goal goal) {
        this.priority = priority;
        this.goal = goal;
    }
    
    public boolean canBeReplacedBy(final WrappedGoal other) {
        return this.isInterruptable() && other.getPriority() < this.getPriority();
    }
    
    @Override
    public boolean canUse() {
        return this.goal.canUse();
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.goal.canContinueToUse();
    }
    
    @Override
    public boolean isInterruptable() {
        return this.goal.isInterruptable();
    }
    
    @Override
    public void start() {
        if (!this.isRunning) {
            this.isRunning = true;
            this.goal.start();
        }
    }
    
    @Override
    public void stop() {
        if (this.isRunning) {
            this.isRunning = false;
            this.goal.stop();
        }
    }
    
    @Override
    public boolean requiresUpdateEveryTick() {
        return this.goal.requiresUpdateEveryTick();
    }
    
    @Override
    protected int adjustedTickDelay(final int adjustment) {
        return this.goal.adjustedTickDelay(adjustment);
    }
    
    @Override
    public void tick() {
        this.goal.tick();
    }
    
    @Override
    public void setFlags(final EnumSet<Flag> flagSet) {
        this.goal.setFlags(flagSet);
    }
    
    @Override
    public OptimizedSmallEnumSet<Flag> getFlags() {
        return this.goal.getFlags();
    }
    
    public boolean isRunning() {
        return this.isRunning;
    }
    
    public int getPriority() {
        return this.priority;
    }
    
    public Goal getGoal() {
        return this.goal;
    }
    
    @Override
    public boolean equals(final Object other) {
        return this == other || (other != null && this.getClass() == other.getClass() && this.goal.equals(((WrappedGoal)other).goal));
    }
    
    @Override
    public int hashCode() {
        return this.goal.hashCode();
    }
}
