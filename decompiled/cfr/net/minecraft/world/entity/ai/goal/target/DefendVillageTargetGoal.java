/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.bukkit.event.entity.EntityTargetEvent;
import org.jspecify.annotations.Nullable;

public class DefendVillageTargetGoal
extends TargetGoal {
    private final IronGolem golem;
    private @Nullable LivingEntity potentialTarget;
    private final TargetingConditions attackTargeting = TargetingConditions.forCombat().range(64.0);
    private static transient /* synthetic */ String JLlJFgnxpG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DefendVillageTargetGoal(IronGolem golem) {
        super(golem, false, true);
        this.golem = golem;
        this.setFlags(EnumSet.of(Goal.Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        Player player1;
        LivingEntity livingEntity;
        AABB aabb = this.golem.getBoundingBox().inflate(10.0, 8.0, 10.0);
        ServerLevel serverLevel = DefendVillageTargetGoal.getServerLevel(this.golem);
        List<Villager> nearbyEntities = serverLevel.getNearbyEntities(Villager.class, this.attackTargeting, this.golem, aabb);
        List<Player> nearbyPlayers = serverLevel.getNearbyPlayers(this.attackTargeting, this.golem, aabb);
        for (LivingEntity livingEntity2 : nearbyEntities) {
            Villager villager = (Villager)livingEntity2;
            for (Player player : nearbyPlayers) {
                int playerReputation = villager.getPlayerReputation(player);
                if (playerReputation > -100) continue;
                this.potentialTarget = player;
            }
        }
        return this.potentialTarget != null && (!((livingEntity = this.potentialTarget) instanceof Player) || !(player1 = (Player)livingEntity).isSpectator() && !player1.isCreative());
    }

    @Override
    public void start() {
        this.golem.setTarget(this.potentialTarget, EntityTargetEvent.TargetReason.DEFEND_VILLAGE);
        super.start();
    }
}

