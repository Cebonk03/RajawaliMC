// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.core.BlockPos;
import java.util.Iterator;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Phantom;
import org.bukkit.entity.Entity;
import com.destroystokyo.paper.event.entity.PhantomPreSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.level.Level;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.Mth;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.CustomSpawner;

public class PhantomSpawner implements CustomSpawner
{
    private int nextTick;
    
    @Override
    public void tick(final ServerLevel level, final boolean spawnEnemies) {
        if (spawnEnemies && level.getGameRules().get(GameRules.SPAWN_PHANTOMS)) {
            if (level.paperConfig().entities.behavior.phantomsSpawnAttemptMaxSeconds <= 0) {
                return;
            }
            final RandomSource randomSource = level.random;
            --this.nextTick;
            if (this.nextTick <= 0) {
                final int spawnAttemptMinSeconds = level.paperConfig().entities.behavior.phantomsSpawnAttemptMinSeconds;
                final int spawnAttemptMaxSeconds = level.paperConfig().entities.behavior.phantomsSpawnAttemptMaxSeconds;
                this.nextTick += (spawnAttemptMinSeconds + randomSource.nextInt(spawnAttemptMaxSeconds - spawnAttemptMinSeconds + 1)) * 20;
                if (level.getSkyDarken() >= 5 || !level.dimensionType().hasSkyLight()) {
                    for (final ServerPlayer serverPlayer : level.players()) {
                        if (!serverPlayer.isSpectator() && (!level.paperConfig().entities.behavior.phantomsDoNotSpawnOnCreativePlayers || !serverPlayer.isCreative())) {
                            final BlockPos blockPos = serverPlayer.blockPosition();
                            if (level.dimensionType().hasSkyLight() && (blockPos.getY() < level.getSeaLevel() || !level.canSeeSky(blockPos))) {
                                continue;
                            }
                            final DifficultyInstance currentDifficultyAt = level.getCurrentDifficultyAt(blockPos);
                            if (!currentDifficultyAt.isHarderThan(randomSource.nextFloat() * 3.0f)) {
                                continue;
                            }
                            final ServerStatsCounter stats = serverPlayer.getStats();
                            final int i = Mth.clamp(stats.getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)), 1, Integer.MAX_VALUE);
                            final int i2 = 24000;
                            if (randomSource.nextInt(i) < 72000) {
                                continue;
                            }
                            final BlockPos blockPos2 = blockPos.above(20 + randomSource.nextInt(15)).east(-10 + randomSource.nextInt(21)).south(-10 + randomSource.nextInt(21));
                            final BlockState blockState = level.getBlockState(blockPos2);
                            final FluidState fluidState = level.getFluidState(blockPos2);
                            if (!NaturalSpawner.isValidEmptySpawnBlock(level, blockPos2, blockState, fluidState, EntityType.PHANTOM)) {
                                continue;
                            }
                            SpawnGroupData spawnGroupData = null;
                            for (int i3 = 1 + randomSource.nextInt(currentDifficultyAt.getDifficulty().getId() + 1), i4 = 0; i4 < i3; ++i4) {
                                final PhantomPreSpawnEvent event = new PhantomPreSpawnEvent(CraftLocation.toBukkit(blockPos2, level), serverPlayer.getBukkitEntity(), CreatureSpawnEvent.SpawnReason.NATURAL);
                                if (!event.callEvent()) {
                                    if (event.shouldAbortSpawn()) {
                                        break;
                                    }
                                }
                                else {
                                    final Phantom phantom = EntityType.PHANTOM.create(level, EntitySpawnReason.NATURAL);
                                    if (phantom != null) {
                                        phantom.spawningEntity = serverPlayer.getUUID();
                                        phantom.snapTo(blockPos2, 0.0f, 0.0f);
                                        spawnGroupData = phantom.finalizeSpawn(level, currentDifficultyAt, EntitySpawnReason.NATURAL, spawnGroupData);
                                        level.addFreshEntityWithPassengers(phantom, CreatureSpawnEvent.SpawnReason.NATURAL);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
