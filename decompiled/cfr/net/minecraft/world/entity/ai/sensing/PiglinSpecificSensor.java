/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

public class PiglinSpecificSensor
extends Sensor<LivingEntity> {
    private static transient /* synthetic */ String mVfyKjntWQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.NEAREST_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_NEMESIS, MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD, MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM, MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN, new MemoryModuleType[]{MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN, MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS, MemoryModuleType.NEARBY_ADULT_PIGLINS, MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT, MemoryModuleType.NEAREST_REPELLENT});
    }

    @Override
    protected void doTick(ServerLevel level, LivingEntity entity) {
        Optional<List<LivingEntity>> optionalNearestLivingEntities;
        Brain<?> brain = entity.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_REPELLENT, PiglinSpecificSensor.findNearestRepellent(level, entity));
        Optional<Object> optional = Optional.empty();
        Optional<Object> optional1 = Optional.empty();
        Optional<Object> optional2 = Optional.empty();
        Optional<Object> optional3 = Optional.empty();
        Optional<Object> optional4 = Optional.empty();
        Optional<Object> optional5 = Optional.empty();
        Optional<Object> optional6 = Optional.empty();
        int i = 0;
        ArrayList<AbstractPiglin> list = Lists.newArrayList();
        ArrayList<AbstractPiglin> list1 = Lists.newArrayList();
        Optional<NearestVisibleLivingEntities> optionalNearestVisibleLivingEntities = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
        if (optionalNearestVisibleLivingEntities.isPresent()) {
            NearestVisibleLivingEntities nearestVisibleLivingEntities = optionalNearestVisibleLivingEntities.get();
            List<LivingEntity> nearbyEntities = nearestVisibleLivingEntities.nearbyEntities;
            Predicate<LivingEntity> lineOfSightTest = nearestVisibleLivingEntities.lineOfSightTest;
            int len = nearbyEntities.size();
            for (int itr = 0; itr < len; ++itr) {
                LivingEntity livingEntity = nearbyEntities.get(itr);
                if (!lineOfSightTest.test(livingEntity)) continue;
                if (livingEntity instanceof Hoglin) {
                    Hoglin hoglin = (Hoglin)livingEntity;
                    if (hoglin.isBaby() && optional2.isEmpty()) {
                        optional2 = Optional.of(hoglin);
                        continue;
                    }
                    if (!hoglin.isAdult()) continue;
                    ++i;
                    if (!optional1.isEmpty() || !hoglin.canBeHunted()) continue;
                    optional1 = Optional.of(hoglin);
                    continue;
                }
                if (livingEntity instanceof PiglinBrute) {
                    PiglinBrute piglinBrute = (PiglinBrute)livingEntity;
                    list.add(piglinBrute);
                    continue;
                }
                if (livingEntity instanceof Piglin) {
                    Piglin piglin = (Piglin)livingEntity;
                    if (piglin.isBaby() && optional3.isEmpty()) {
                        optional3 = Optional.of(piglin);
                        continue;
                    }
                    if (!piglin.isAdult()) continue;
                    list.add(piglin);
                    continue;
                }
                if (livingEntity instanceof Player) {
                    Player player = (Player)livingEntity;
                    if (optional5.isEmpty() && !PiglinAi.isWearingSafeArmor(player) && entity.canAttack(livingEntity)) {
                        optional5 = Optional.of(player);
                    }
                    if (!optional6.isEmpty() || player.isSpectator() || !PiglinAi.isPlayerHoldingLovedItem(player)) continue;
                    optional6 = Optional.of(player);
                    continue;
                }
                if (!optional.isEmpty() || !(livingEntity instanceof WitherSkeleton) && !(livingEntity instanceof WitherBoss)) {
                    if (!optional4.isEmpty() || !PiglinAi.isZombified(livingEntity.getType())) continue;
                    optional4 = Optional.of(livingEntity);
                    continue;
                }
                optional = Optional.of((Mob)livingEntity);
            }
        }
        if ((optionalNearestLivingEntities = brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES)).isPresent()) {
            List<LivingEntity> nearestLivingEntities = optionalNearestLivingEntities.get();
            int len = nearestLivingEntities.size();
            for (int itr = 0; itr < len; ++itr) {
                AbstractPiglin abstractPiglin;
                LivingEntity livingEntity = nearestLivingEntities.get(itr);
                if (!(livingEntity instanceof AbstractPiglin) || !(abstractPiglin = (AbstractPiglin)livingEntity).isAdult()) continue;
                list1.add(abstractPiglin);
            }
        }
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS, optional);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN, optional1);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN, optional2);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, optional4);
        brain.setMemory(MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD, optional5);
        brain.setMemory(MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM, optional6);
        brain.setMemory(MemoryModuleType.NEARBY_ADULT_PIGLINS, list1);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS, list);
        brain.setMemory(MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, list.size());
        brain.setMemory(MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT, i);
    }

    private static Optional<BlockPos> findNearestRepellent(ServerLevel level, LivingEntity livingEntity) {
        return BlockPos.findClosestMatch(livingEntity.blockPosition(), 8, 4, pos -> PiglinSpecificSensor.isValidRepellent(level, pos));
    }

    private static boolean isValidRepellent(ServerLevel level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        boolean isPiglinRepellents = blockState.is(BlockTags.PIGLIN_REPELLENTS);
        return isPiglinRepellents && blockState.is(Blocks.SOUL_CAMPFIRE) ? CampfireBlock.isLitCampfire(blockState) : isPiglinRepellents;
    }
}

