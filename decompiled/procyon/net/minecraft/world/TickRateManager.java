// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.TimeUtil;

public class TickRateManager
{
    public static final float MIN_TICKRATE = 1.0f;
    protected float tickrate;
    protected long nanosecondsPerTick;
    protected int frozenTicksToRun;
    protected boolean runGameElements;
    protected boolean isFrozen;
    
    public TickRateManager() {
        this.tickrate = 20.0f;
        this.nanosecondsPerTick = TimeUtil.NANOSECONDS_PER_SECOND / 20L;
        this.frozenTicksToRun = 0;
        this.runGameElements = true;
        this.isFrozen = false;
    }
    
    public void setTickRate(final float tickRate) {
        this.tickrate = Math.max(tickRate, 1.0f);
        this.nanosecondsPerTick = (long)(TimeUtil.NANOSECONDS_PER_SECOND / (double)this.tickrate);
    }
    
    public float tickrate() {
        return this.tickrate;
    }
    
    public float millisecondsPerTick() {
        return this.nanosecondsPerTick / (float)TimeUtil.NANOSECONDS_PER_MILLISECOND;
    }
    
    public long nanosecondsPerTick() {
        return this.nanosecondsPerTick;
    }
    
    public boolean runsNormally() {
        return this.runGameElements;
    }
    
    public boolean isSteppingForward() {
        return this.frozenTicksToRun > 0;
    }
    
    public void setFrozenTicksToRun(final int frozenTicksToRun) {
        this.frozenTicksToRun = frozenTicksToRun;
    }
    
    public int frozenTicksToRun() {
        return this.frozenTicksToRun;
    }
    
    public void setFrozen(final boolean frozen) {
        this.isFrozen = frozen;
    }
    
    public boolean isFrozen() {
        return this.isFrozen;
    }
    
    public void tick() {
        this.runGameElements = (!this.isFrozen || this.frozenTicksToRun > 0);
        if (this.frozenTicksToRun > 0) {
            --this.frozenTicksToRun;
        }
    }
    
    public boolean isEntityFrozen(final Entity entity) {
        return !this.runsNormally() && !(entity instanceof Player) && entity.countPlayerPassengers() <= 0;
    }
}
