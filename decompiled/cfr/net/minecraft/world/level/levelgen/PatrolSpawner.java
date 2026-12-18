/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class PatrolSpawner
implements CustomSpawner {
    private int nextTick;
    private static transient /* synthetic */ String mJRDGGBYvX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void tick(ServerLevel level, boolean spawnEnemies) {
        if (level.paperConfig().entities.behavior.pillagerPatrols.disable || level.paperConfig().entities.behavior.pillagerPatrols.spawnChance == 0.0) {
            return;
        }
        if (spawnEnemies && level.getGameRules().get(GameRules.SPAWN_PATROLS).booleanValue()) {
            int patrolSpawnDelay;
            RandomSource randomSource = level.random;
            int size = level.players().size();
            if (size < 1) {
                return;
            }
            ServerPlayer player = level.players().get(randomSource.nextInt(size));
            if (player.isSpectator()) {
                return;
            }
            if (level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.perPlayer) {
                --player.patrolSpawnDelay;
                patrolSpawnDelay = player.patrolSpawnDelay;
            } else {
                --this.nextTick;
                patrolSpawnDelay = this.nextTick;
            }
            if (patrolSpawnDelay <= 0) {
                long dayCount = level.paperConfig().entities.behavior.pillagerPatrols.start.perPlayer ? (long)player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) / 24000L : level.getDayCount();
                if (level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.perPlayer) {
                    player.patrolSpawnDelay += level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.ticks + randomSource.nextInt(1200);
                } else {
                    this.nextTick += level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.ticks + randomSource.nextInt(1200);
                }
                if (dayCount >= (long)level.paperConfig().entities.behavior.pillagerPatrols.start.day && level.isBrightOutside() && randomSource.nextDouble() < level.paperConfig().entities.behavior.pillagerPatrols.spawnChance && size >= 1 && !player.isSpectator() && !level.isCloseToVillage(player.blockPosition(), 2)) {
                    int i = (24 + randomSource.nextInt(24)) * (randomSource.nextBoolean() ? -1 : 1);
                    int i1 = (24 + randomSource.nextInt(24)) * (randomSource.nextBoolean() ? -1 : 1);
                    BlockPos.MutableBlockPos mutableBlockPos = player.blockPosition().mutable().move(i, 0, i1);
                    int i2 = 10;
                    if (level.hasChunksAt(mutableBlockPos.getX() - 10, mutableBlockPos.getZ() - 10, mutableBlockPos.getX() + 10, mutableBlockPos.getZ() + 10) && level.environmentAttributes().getValue(EnvironmentAttributes.CAN_PILLAGER_PATROL_SPAWN, mutableBlockPos).booleanValue()) {
                        int i3 = (int)Math.ceil(level.getCurrentDifficultyAt(mutableBlockPos).getEffectiveDifficulty()) + 1;
                        for (int i4 = 0; i4 < i3; ++i4) {
                            mutableBlockPos.setY(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, mutableBlockPos).getY());
                            if (i4 == 0) {
                                if (!this.spawnPatrolMember(level, mutableBlockPos, randomSource, true)) {
                                    break;
                                }
                            } else {
                                this.spawnPatrolMember(level, mutableBlockPos, randomSource, false);
                            }
                            mutableBlockPos.setX(mutableBlockPos.getX() + randomSource.nextInt(5) - randomSource.nextInt(5));
                            mutableBlockPos.setZ(mutableBlockPos.getZ() + randomSource.nextInt(5) - randomSource.nextInt(5));
                        }
                    }
                }
            }
        }
    }

    private boolean spawnPatrolMember(ServerLevel level, BlockPos pos, RandomSource random, boolean leader) {
        BlockState blockState = level.getBlockState(pos);
        if (!NaturalSpawner.isValidEmptySpawnBlock(level, pos, blockState, blockState.getFluidState(), EntityType.PILLAGER)) {
            return false;
        }
        if (!PatrollingMonster.checkPatrollingMonsterSpawnRules(EntityType.PILLAGER, level, EntitySpawnReason.PATROL, pos, random)) {
            return false;
        }
        PatrollingMonster patrollingMonster = EntityType.PILLAGER.create(level, EntitySpawnReason.PATROL);
        if (patrollingMonster != null) {
            if (leader) {
                patrollingMonster.setPatrolLeader(true);
                patrollingMonster.findPatrolTarget();
            }
            patrollingMonster.setPos(pos.getX(), pos.getY(), pos.getZ());
            patrollingMonster.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.PATROL, null);
            level.addFreshEntityWithPassengers(patrollingMonster, CreatureSpawnEvent.SpawnReason.PATROL);
            return true;
        }
        return false;
    }
}

