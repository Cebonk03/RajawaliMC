/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.player.Player;

public class PlayerSensor
extends Sensor<LivingEntity> {
    private static transient /* synthetic */ String tqRyyYnBNb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_PLAYERS, MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS);
    }

    @Override
    protected void doTick(ServerLevel level, LivingEntity entity) {
        ArrayList<Player> list = new ArrayList<Player>();
        for (Player player : level.players()) {
            if (!EntitySelector.NO_SPECTATORS.test(player) || !entity.closerThan(player, this.getFollowDistance(entity))) continue;
            list.add(player);
        }
        list.sort(Comparator.comparingDouble(entity::distanceToSqr));
        Brain<?> brain = entity.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_PLAYERS, list);
        ArrayList<Player> arrayList = new ArrayList<Player>();
        ArrayList<Player> list2 = new ArrayList<Player>();
        for (Player player : list) {
            if (!PlayerSensor.isEntityTargetable(level, entity, player)) continue;
            arrayList.add(player);
            if (!PlayerSensor.isEntityAttackable(level, entity, player)) continue;
            list2.add(player);
        }
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER, arrayList.isEmpty() ? null : (Player)arrayList.get(0));
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYERS, list2);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, list2.isEmpty() ? null : (Player)list2.get(0));
    }

    protected double getFollowDistance(LivingEntity entity) {
        return entity.getAttributeValue(Attributes.FOLLOW_RANGE);
    }
}

