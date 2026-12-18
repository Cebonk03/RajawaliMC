// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import java.util.EnumSet;
import net.minecraft.world.entity.npc.villager.AbstractVillager;

public class TradeWithPlayerGoal extends Goal
{
    private final AbstractVillager mob;
    
    public TradeWithPlayerGoal(final AbstractVillager mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.JUMP, Flag.MOVE));
    }
    
    @Override
    public boolean canUse() {
        if (!this.mob.isAlive()) {
            return false;
        }
        if (this.mob.isInWater()) {
            return false;
        }
        if (!this.mob.onGround()) {
            return false;
        }
        if (this.mob.hurtMarked) {
            return false;
        }
        final Player tradingPlayer = this.mob.getTradingPlayer();
        return tradingPlayer != null && this.mob.distanceToSqr(tradingPlayer) <= 16.0;
    }
    
    @Override
    public void start() {
        this.mob.getNavigation().stop();
    }
    
    @Override
    public void stop() {
        this.mob.setTradingPlayer(null);
    }
}
