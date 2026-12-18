// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import java.util.function.Predicate;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import java.util.List;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import com.google.common.collect.Lists;
import net.minecraft.core.BlockPos;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;

public class PiglinSpecificSensor extends Sensor<LivingEntity>
{
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.NEAREST_LIVING_ENTITIES, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.NEAREST_VISIBLE_NEMESIS, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN, MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN, MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS, MemoryModuleType.NEARBY_ADULT_PIGLINS, MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT, MemoryModuleType.NEAREST_REPELLENT);
    }
    
    @Override
    protected void doTick(final ServerLevel level, final LivingEntity entity) {
        final Brain<?> brain = entity.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_REPELLENT, findNearestRepellent(level, entity));
        Optional<Mob> optional = Optional.empty();
        Optional<Hoglin> optional2 = Optional.empty();
        Optional<Hoglin> optional3 = Optional.empty();
        Optional<Piglin> optional4 = Optional.empty();
        Optional<LivingEntity> optional5 = Optional.empty();
        Optional<Player> optional6 = Optional.empty();
        Optional<Player> optional7 = Optional.empty();
        int i = 0;
        final List<AbstractPiglin> list = (List<AbstractPiglin>)Lists.newArrayList();
        final List<AbstractPiglin> list2 = (List<AbstractPiglin>)Lists.newArrayList();
        final Optional<NearestVisibleLivingEntities> optionalNearestVisibleLivingEntities = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
        if (optionalNearestVisibleLivingEntities.isPresent()) {
            final NearestVisibleLivingEntities nearestVisibleLivingEntities = optionalNearestVisibleLivingEntities.get();
            final List<LivingEntity> nearbyEntities = nearestVisibleLivingEntities.nearbyEntities;
            final Predicate<LivingEntity> lineOfSightTest = nearestVisibleLivingEntities.lineOfSightTest;
            for (int itr = 0, len = nearbyEntities.size(); itr < len; ++itr) {
                final LivingEntity livingEntity = nearbyEntities.get(itr);
                if (lineOfSightTest.test(livingEntity)) {
                    if (livingEntity instanceof final Hoglin hoglin) {
                        if (hoglin.isBaby() && optional3.isEmpty()) {
                            optional3 = Optional.of(hoglin);
                        }
                        else if (hoglin.isAdult()) {
                            ++i;
                            if (optional2.isEmpty() && hoglin.canBeHunted()) {
                                optional2 = Optional.of(hoglin);
                            }
                        }
                    }
                    else if (livingEntity instanceof final PiglinBrute piglinBrute) {
                        list.add(piglinBrute);
                    }
                    else if (livingEntity instanceof final Piglin piglin) {
                        if (piglin.isBaby() && optional4.isEmpty()) {
                            optional4 = Optional.of(piglin);
                        }
                        else if (piglin.isAdult()) {
                            list.add(piglin);
                        }
                    }
                    else if (livingEntity instanceof final Player player) {
                        if (optional6.isEmpty() && !PiglinAi.isWearingSafeArmor(player) && entity.canAttack(livingEntity)) {
                            optional6 = Optional.of(player);
                        }
                        if (optional7.isEmpty() && !player.isSpectator() && PiglinAi.isPlayerHoldingLovedItem(player)) {
                            optional7 = Optional.of(player);
                        }
                    }
                    else if (!optional.isEmpty() || (!(livingEntity instanceof WitherSkeleton) && !(livingEntity instanceof WitherBoss))) {
                        if (optional5.isEmpty() && PiglinAi.isZombified(livingEntity.getType())) {
                            optional5 = Optional.of(livingEntity);
                        }
                    }
                    else {
                        optional = Optional.of(livingEntity);
                    }
                }
            }
        }
        final Optional<List<LivingEntity>> optionalNearestLivingEntities = brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES);
        if (optionalNearestLivingEntities.isPresent()) {
            final List<LivingEntity> nearestLivingEntities = optionalNearestLivingEntities.get();
            for (int itr2 = 0, len2 = nearestLivingEntities.size(); itr2 < len2; ++itr2) {
                final AbstractPiglin value = nearestLivingEntities.get(itr2);
                if (value instanceof AbstractPiglin) {
                    final AbstractPiglin abstractPiglin = value;
                    if (abstractPiglin.isAdult()) {
                        list2.add(abstractPiglin);
                    }
                }
            }
        }
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS, optional);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN, optional2);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN, optional3);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, optional5);
        brain.setMemory(MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD, optional6);
        brain.setMemory(MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM, optional7);
        brain.setMemory(MemoryModuleType.NEARBY_ADULT_PIGLINS, list2);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS, list);
        brain.setMemory(MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, list.size());
        brain.setMemory(MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT, i);
    }
    
    private static Optional<BlockPos> findNearestRepellent(final ServerLevel level, final LivingEntity livingEntity) {
        return BlockPos.findClosestMatch(livingEntity.blockPosition(), 8, 4, pos -> isValidRepellent(level, pos));
    }
    
    private static boolean isValidRepellent(final ServerLevel level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        final boolean isPiglinRepellents = blockState.is(BlockTags.PIGLIN_REPELLENTS);
        return (isPiglinRepellents && blockState.is(Blocks.SOUL_CAMPFIRE)) ? CampfireBlock.isLitCampfire(blockState) : isPiglinRepellents;
    }
}
