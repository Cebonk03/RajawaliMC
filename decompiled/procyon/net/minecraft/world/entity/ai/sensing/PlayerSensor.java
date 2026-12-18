// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.server.level.ServerPlayer;
import java.util.Iterator;
import java.util.function.ToDoubleFunction;
import java.util.Comparator;
import java.util.Objects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import java.util.ArrayList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import java.util.List;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

public class PlayerSensor extends Sensor<LivingEntity>
{
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.NEAREST_PLAYERS, (MemoryModuleType<List<Player>>)MemoryModuleType.NEAREST_VISIBLE_PLAYER, (MemoryModuleType<List<Player>>)MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS);
    }
    
    @Override
    protected void doTick(final ServerLevel level, final LivingEntity entity) {
        final List<Player> list = new ArrayList<Player>();
        for (final Player player : level.players()) {
            if (EntitySelector.NO_SPECTATORS.test(player)) {
                if (!entity.closerThan(player, this.getFollowDistance(entity))) {
                    continue;
                }
                list.add(player);
            }
        }
        final List<Player> list4 = list;
        Objects.requireNonNull(entity);
        list4.sort(Comparator.comparingDouble((ToDoubleFunction<? super Player>)entity::distanceToSqr));
        final Brain<?> brain = entity.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_PLAYERS, list);
        final List<Player> list2 = new ArrayList<Player>();
        final List<Player> list3 = new ArrayList<Player>();
        for (final Player player2 : list) {
            if (Sensor.isEntityTargetable(level, entity, player2)) {
                list2.add(player2);
                if (!Sensor.isEntityAttackable(level, entity, player2)) {
                    continue;
                }
                list3.add(player2);
            }
        }
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER, list2.isEmpty() ? null : list2.get(0));
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS, list3);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, list3.isEmpty() ? null : list3.get(0));
    }
    
    protected double getFollowDistance(final LivingEntity entity) {
        return entity.getAttributeValue(Attributes.FOLLOW_RANGE);
    }
}
