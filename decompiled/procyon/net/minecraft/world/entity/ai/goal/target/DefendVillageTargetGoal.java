// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal.target;

import org.bukkit.event.entity.EntityTargetEvent;
import java.util.Iterator;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.Entity;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;

public class DefendVillageTargetGoal extends TargetGoal
{
    private final IronGolem golem;
    private LivingEntity potentialTarget;
    private final TargetingConditions attackTargeting;
    
    public DefendVillageTargetGoal(final IronGolem golem) {
        super(golem, false, true);
        this.attackTargeting = TargetingConditions.forCombat().range(64.0);
        this.golem = golem;
        this.setFlags(EnumSet.of(Flag.TARGET));
    }
    
    @Override
    public boolean canUse() {
        final AABB aabb = this.golem.getBoundingBox().inflate(10.0, 8.0, 10.0);
        final ServerLevel serverLevel = Goal.getServerLevel(this.golem);
        final List<? extends LivingEntity> nearbyEntities = serverLevel.getNearbyEntities((Class<? extends LivingEntity>)Villager.class, this.attackTargeting, this.golem, aabb);
        final List<Player> nearbyPlayers = serverLevel.getNearbyPlayers(this.attackTargeting, this.golem, aabb);
        for (final LivingEntity livingEntity : nearbyEntities) {
            final Villager villager = (Villager)livingEntity;
            for (final Player player : nearbyPlayers) {
                final int playerReputation = villager.getPlayerReputation(player);
                if (playerReputation <= -100) {
                    this.potentialTarget = player;
                }
            }
        }
        if (this.potentialTarget != null) {
            final LivingEntity potentialTarget = this.potentialTarget;
            if (potentialTarget instanceof final Player player2) {
                if (player2.isSpectator() || player2.isCreative()) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
    
    @Override
    public void start() {
        this.golem.setTarget(this.potentialTarget, EntityTargetEvent.TargetReason.DEFEND_VILLAGE);
        super.start();
    }
}
