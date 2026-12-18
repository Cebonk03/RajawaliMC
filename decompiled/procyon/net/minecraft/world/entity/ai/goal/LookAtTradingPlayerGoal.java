// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.villager.AbstractVillager;

public class LookAtTradingPlayerGoal extends LookAtPlayerGoal
{
    private final AbstractVillager villager;
    
    public LookAtTradingPlayerGoal(final AbstractVillager villager) {
        super(villager, Player.class, 8.0f);
        this.villager = villager;
    }
    
    @Override
    public boolean canUse() {
        if (this.villager.isTrading()) {
            super.lookAt = this.villager.getTradingPlayer();
            return true;
        }
        return false;
    }
}
