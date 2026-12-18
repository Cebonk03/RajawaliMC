// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import java.util.Iterator;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import java.util.BitSet;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.EntityTargetEvent;
import java.util.function.Function;
import java.util.Comparator;
import java.util.Objects;
import java.util.ArrayList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiPredicate;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.PathfinderMob;

public class TemptingSensor extends Sensor<PathfinderMob>
{
    private static final TargetingConditions TEMPT_TARGETING;
    private final BiPredicate<PathfinderMob, ItemStack> temptations;
    private final int globalTemptationLookupIndex;
    
    public TemptingSensor(final Predicate<ItemStack> temptations) {
        this.temptations = ((pathfinderMob, itemStack) -> temptations.test(itemStack));
        this.globalTemptationLookupIndex = GlobalTemptationLookup.indexFor(temptations);
    }
    
    public static TemptingSensor forAnimal() {
        return new TemptingSensor((pathfinderMob, itemStack) -> {
            final boolean b;
            if (pathfinderMob instanceof final Animal animal) {
                if (animal.isFood(itemStack)) {
                    return b;
                }
            }
            return b;
        });
    }
    
    private TemptingSensor(final BiPredicate<PathfinderMob, ItemStack> temptations) {
        this.temptations = temptations;
        this.globalTemptationLookupIndex = -1;
    }
    
    @Override
    protected void doTick(final ServerLevel level, final PathfinderMob entity) {
        final Brain<?> brain = entity.getBrain();
        final TargetingConditions targetingConditions = TemptingSensor.TEMPT_TARGETING.copy().range((float)entity.getAttributeValue(Attributes.TEMPT_RANGE));
        Player targetPlayer = null;
        if (this.globalTemptationLookupIndex != -1) {
            final GlobalTemptationLookup lookup = level.getTemptGoalLookup();
            final BitSet lookupBitSet = lookup.getBitSet(this.globalTemptationLookupIndex);
            final ServerPlayer[] players = lookup.players();
            if (!lookup.isCalculated(this.globalTemptationLookupIndex)) {
                for (int i = 0; i < players.length; ++i) {
                    final ServerPlayer serverPlayer = players[i];
                    lookupBitSet.set(i, EntitySelector.NO_SPECTATORS.test(serverPlayer) && this.playerHoldingTemptation(entity, serverPlayer));
                }
                lookup.setCalculated(this.globalTemptationLookupIndex);
            }
            double d = -1.0;
            ServerPlayer nearestPlayer = null;
            final double entityX = entity.getX();
            final double entityY = entity.getY();
            final double entityZ = entity.getZ();
            for (int j = lookupBitSet.nextSetBit(0); j >= 0; j = lookupBitSet.nextSetBit(j + 1)) {
                final ServerPlayer player = players[j];
                if (targetingConditions.test(level, entity, player) && !entity.hasPassenger(player)) {
                    final double d2 = player.distanceToSqr(entityX, entityY, entityZ);
                    if (d == -1.0 || d2 < d) {
                        d = d2;
                        nearestPlayer = player;
                    }
                }
            }
            targetPlayer = nearestPlayer;
        }
        else {
            final List<Player> list = new ArrayList<Player>();
            for (final Player player2 : level.players()) {
                if (!player2.isSpectator() && targetingConditions.test(level, entity, player2) && this.playerHoldingTemptation(entity, player2) && !entity.hasPassenger(player2)) {
                    list.add(player2);
                }
            }
            if (!list.isEmpty()) {
                final List<Player> list2 = list;
                Objects.requireNonNull(entity);
                list2.sort(Comparator.comparing((Function<? super Player, ? extends Comparable>)entity::distanceToSqr));
                targetPlayer = list.get(0);
            }
        }
        if (targetPlayer != null) {
            final Player player3 = targetPlayer;
            final EntityTargetLivingEntityEvent event = CraftEventFactory.callEntityTargetLivingEvent(entity, player3, EntityTargetEvent.TargetReason.TEMPT);
            if (event.isCancelled()) {
                return;
            }
            final org.bukkit.entity.LivingEntity target2 = event.getTarget();
            if (target2 instanceof final CraftHumanEntity target) {
                brain.setMemory(MemoryModuleType.TEMPTING_PLAYER, target.getHandle());
            }
            else {
                brain.eraseMemory(MemoryModuleType.TEMPTING_PLAYER);
            }
        }
        else {
            brain.eraseMemory(MemoryModuleType.TEMPTING_PLAYER);
        }
    }
    
    private boolean playerHoldingTemptation(final PathfinderMob mob, final Player player) {
        return this.isTemptation(mob, player.getMainHandItem()) || this.isTemptation(mob, player.getOffhandItem());
    }
    
    private boolean isTemptation(final PathfinderMob mob, final ItemStack stack) {
        return this.temptations.test(mob, stack);
    }
    
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.TEMPTING_PLAYER);
    }
    
    static {
        TEMPT_TARGETING = TargetingConditions.forNonCombat().ignoreLineOfSight();
    }
}
