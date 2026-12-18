// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.CustomSpawner;

public class PatrolSpawner implements CustomSpawner
{
    private int nextTick;
    
    @Override
    public void tick(final ServerLevel level, final boolean spawnEnemies) {
        if (level.paperConfig().entities.behavior.pillagerPatrols.disable || level.paperConfig().entities.behavior.pillagerPatrols.spawnChance == 0.0) {
            return;
        }
        if (spawnEnemies && level.getGameRules().get(GameRules.SPAWN_PATROLS)) {
            final RandomSource randomSource = level.random;
            final int size = level.players().size();
            if (size < 1) {
                return;
            }
            final ServerPlayer player = level.players().get(randomSource.nextInt(size));
            if (player.isSpectator()) {
                return;
            }
            int patrolSpawnDelay;
            if (level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.perPlayer) {
                final ServerPlayer serverPlayer = player;
                --serverPlayer.patrolSpawnDelay;
                patrolSpawnDelay = player.patrolSpawnDelay;
            }
            else {
                --this.nextTick;
                patrolSpawnDelay = this.nextTick;
            }
            if (patrolSpawnDelay <= 0) {
                long dayCount;
                if (level.paperConfig().entities.behavior.pillagerPatrols.start.perPlayer) {
                    dayCount = player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) / 24000L;
                }
                else {
                    dayCount = level.getDayCount();
                }
                if (level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.perPlayer) {
                    final ServerPlayer serverPlayer2 = player;
                    serverPlayer2.patrolSpawnDelay += level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.ticks + randomSource.nextInt(1200);
                }
                else {
                    this.nextTick += level.paperConfig().entities.behavior.pillagerPatrols.spawnDelay.ticks + randomSource.nextInt(1200);
                }
                if (dayCount >= level.paperConfig().entities.behavior.pillagerPatrols.start.day && level.isBrightOutside() && randomSource.nextDouble() < level.paperConfig().entities.behavior.pillagerPatrols.spawnChance && size >= 1 && !player.isSpectator() && !level.isCloseToVillage(player.blockPosition(), 2)) {
                    final int i = (24 + randomSource.nextInt(24)) * (randomSource.nextBoolean() ? -1 : 1);
                    final int i2 = (24 + randomSource.nextInt(24)) * (randomSource.nextBoolean() ? -1 : 1);
                    final BlockPos.MutableBlockPos mutableBlockPos = player.blockPosition().mutable().move(i, 0, i2);
                    final int i3 = 10;
                    if (level.hasChunksAt(mutableBlockPos.getX() - 10, mutableBlockPos.getZ() - 10, mutableBlockPos.getX() + 10, mutableBlockPos.getZ() + 10) && level.environmentAttributes().getValue(EnvironmentAttributes.CAN_PILLAGER_PATROL_SPAWN, mutableBlockPos)) {
                        for (int i4 = (int)Math.ceil(level.getCurrentDifficultyAt(mutableBlockPos).getEffectiveDifficulty()) + 1, i5 = 0; i5 < i4; ++i5) {
                            mutableBlockPos.setY(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, mutableBlockPos).getY());
                            if (i5 == 0) {
                                if (!this.spawnPatrolMember(level, mutableBlockPos, randomSource, true)) {
                                    break;
                                }
                            }
                            else {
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
    
    private boolean spawnPatrolMember(final ServerLevel level, final BlockPos pos, final RandomSource random, final boolean leader) {
        final BlockState blockState = level.getBlockState(pos);
        if (!NaturalSpawner.isValidEmptySpawnBlock(level, pos, blockState, blockState.getFluidState(), EntityType.PILLAGER)) {
            return false;
        }
        if (!PatrollingMonster.checkPatrollingMonsterSpawnRules(EntityType.PILLAGER, level, EntitySpawnReason.PATROL, pos, random)) {
            return false;
        }
        final PatrollingMonster patrollingMonster = EntityType.PILLAGER.create(level, EntitySpawnReason.PATROL);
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
