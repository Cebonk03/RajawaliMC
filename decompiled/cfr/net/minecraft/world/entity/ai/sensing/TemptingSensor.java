/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;

public class TemptingSensor
extends Sensor<PathfinderMob> {
    private static final TargetingConditions TEMPT_TARGETING = TargetingConditions.forNonCombat().ignoreLineOfSight();
    private final BiPredicate<PathfinderMob, ItemStack> temptations;
    private final int globalTemptationLookupIndex;
    private static transient /* synthetic */ String SzwqSOLaXU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public TemptingSensor(Predicate<ItemStack> temptations) {
        this.temptations = (pathfinderMob, itemStack) -> temptations.test((ItemStack)itemStack);
        this.globalTemptationLookupIndex = GlobalTemptationLookup.indexFor(temptations);
    }

    public static TemptingSensor forAnimal() {
        return new TemptingSensor((pathfinderMob, itemStack) -> {
            Animal animal;
            return pathfinderMob instanceof Animal && (animal = (Animal)pathfinderMob).isFood((ItemStack)itemStack);
        });
    }

    private TemptingSensor(BiPredicate<PathfinderMob, ItemStack> temptations) {
        this.temptations = temptations;
        this.globalTemptationLookupIndex = -1;
    }

    @Override
    protected void doTick(ServerLevel level, PathfinderMob entity) {
        Brain<?> brain = entity.getBrain();
        TargetingConditions targetingConditions = TEMPT_TARGETING.copy().range((float)entity.getAttributeValue(Attributes.TEMPT_RANGE));
        Player targetPlayer = null;
        if (this.globalTemptationLookupIndex != -1) {
            GlobalTemptationLookup lookup = level.getTemptGoalLookup();
            BitSet lookupBitSet = lookup.getBitSet(this.globalTemptationLookupIndex);
            ServerPlayer[] serverPlayerArray = lookup.players();
            if (!lookup.isCalculated(this.globalTemptationLookupIndex)) {
                for (int i = 0; i < serverPlayerArray.length; ++i) {
                    ServerPlayer serverPlayer = serverPlayerArray[i];
                    lookupBitSet.set(i, EntitySelector.NO_SPECTATORS.test(serverPlayer) && this.playerHoldingTemptation(entity, serverPlayer));
                }
                lookup.setCalculated(this.globalTemptationLookupIndex);
            }
            double d = -1.0;
            ServerPlayer nearestPlayer = null;
            double entityX = entity.getX();
            double entityY = entity.getY();
            double entityZ = entity.getZ();
            int i = lookupBitSet.nextSetBit(0);
            while (i >= 0) {
                ServerPlayer player = serverPlayerArray[i];
                if (targetingConditions.test(level, entity, player) && !entity.hasPassenger(player)) {
                    double d1 = player.distanceToSqr(entityX, entityY, entityZ);
                    if (d == -1.0 || d1 < d) {
                        d = d1;
                        nearestPlayer = player;
                    }
                }
                i = lookupBitSet.nextSetBit(i + 1);
            }
            targetPlayer = nearestPlayer;
        } else {
            ArrayList<Player> list = new ArrayList<Player>();
            for (Player player : level.players()) {
                if (player.isSpectator() || !targetingConditions.test(level, entity, player) || !this.playerHoldingTemptation(entity, player) || entity.hasPassenger(player)) continue;
                list.add(player);
            }
            if (!list.isEmpty()) {
                list.sort(Comparator.comparing(entity::distanceToSqr));
                targetPlayer = (Player)list.get(0);
            }
        }
        if (targetPlayer != null) {
            Player player = targetPlayer;
            EntityTargetLivingEntityEvent event = CraftEventFactory.callEntityTargetLivingEvent(entity, player, EntityTargetEvent.TargetReason.TEMPT);
            if (event.isCancelled()) {
                return;
            }
            LivingEntity livingEntity = event.getTarget();
            if (livingEntity instanceof CraftHumanEntity) {
                CraftHumanEntity craftHumanEntity = (CraftHumanEntity)livingEntity;
                brain.setMemory(MemoryModuleType.TEMPTING_PLAYER, craftHumanEntity.getHandle());
            } else {
                brain.eraseMemory(MemoryModuleType.TEMPTING_PLAYER);
            }
        } else {
            brain.eraseMemory(MemoryModuleType.TEMPTING_PLAYER);
        }
    }

    private boolean playerHoldingTemptation(PathfinderMob mob, Player player) {
        return this.isTemptation(mob, player.getMainHandItem()) || this.isTemptation(mob, player.getOffhandItem());
    }

    private boolean isTemptation(PathfinderMob mob, ItemStack stack) {
        return this.temptations.test(mob, stack);
    }

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.TEMPTING_PLAYER);
    }
}

