// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.entity.ai;

import java.util.EnumSet;
import org.bukkit.entity.Mob;

public class PaperGoal<T extends Mob> implements Goal<T>
{
    private final net.minecraft.world.entity.ai.goal.Goal handle;
    private final GoalKey<T> key;
    private final EnumSet<GoalType> types;
    
    public PaperGoal(final net.minecraft.world.entity.ai.goal.Goal handle) {
        this.handle = handle;
        this.key = MobGoalHelper.getKey(handle.getClass());
        this.types = MobGoalHelper.vanillaToPaper(handle);
    }
    
    public net.minecraft.world.entity.ai.goal.Goal getHandle() {
        return this.handle;
    }
    
    @Override
    public boolean shouldActivate() {
        return this.handle.canUse();
    }
    
    @Override
    public boolean shouldStayActive() {
        return this.handle.canContinueToUse();
    }
    
    @Override
    public void start() {
        this.handle.start();
    }
    
    @Override
    public void stop() {
        this.handle.stop();
    }
    
    @Override
    public void tick() {
        this.handle.tick();
    }
    
    @Override
    public GoalKey<T> getKey() {
        return this.key;
    }
    
    @Override
    public EnumSet<GoalType> getTypes() {
        return this.types;
    }
    
    @Override
    public String toString() {
        return this.key.toString();
    }
}
