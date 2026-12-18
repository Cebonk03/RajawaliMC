// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.entity.ai;

import net.minecraft.world.entity.ai.goal.Goal;
import org.bukkit.entity.Mob;

public class PaperCustomGoal<T extends Mob> extends Goal
{
    private final com.destroystokyo.paper.entity.ai.Goal<T> handle;
    
    public PaperCustomGoal(final com.destroystokyo.paper.entity.ai.Goal<T> handle) {
        this.handle = handle;
        this.setFlags(MobGoalHelper.paperToVanilla(handle.getTypes()));
        if (this.getFlags().size() == 0) {
            this.addFlag(Flag.UNKNOWN_BEHAVIOR);
        }
    }
    
    @Override
    public boolean canUse() {
        return this.handle.shouldActivate();
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.handle.shouldStayActive();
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
    
    public com.destroystokyo.paper.entity.ai.Goal<T> getHandle() {
        return this.handle;
    }
    
    public GoalKey<T> getKey() {
        return this.handle.getKey();
    }
}
