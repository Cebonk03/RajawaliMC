// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.npc.wanderingtrader;

import net.minecraft.core.Holder;
import java.util.Iterator;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.TraderLlama;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.CustomSpawner;

public class WanderingTraderSpawner implements CustomSpawner
{
    private static final int DEFAULT_TICK_DELAY = 1200;
    public static final int DEFAULT_SPAWN_DELAY = 24000;
    private static final int MIN_SPAWN_CHANCE = 25;
    private static final int MAX_SPAWN_CHANCE = 75;
    private static final int SPAWN_CHANCE_INCREASE = 25;
    private static final int SPAWN_ONE_IN_X_CHANCE = 10;
    private static final int NUMBER_OF_SPAWN_ATTEMPTS = 10;
    private final RandomSource random;
    private final ServerLevelData serverLevelData;
    private int tickDelay;
    private int spawnDelay;
    private int spawnChance;
    
    public WanderingTraderSpawner(final ServerLevelData serverLevelData) {
        this.random = RandomSource.create();
        this.serverLevelData = serverLevelData;
        this.tickDelay = Integer.MIN_VALUE;
    }
    
    @Override
    public void tick(final ServerLevel level, final boolean spawnEnemies) {
        if (this.tickDelay == Integer.MIN_VALUE) {
            this.tickDelay = level.paperConfig().entities.spawning.wanderingTrader.spawnMinuteLength;
            this.spawnDelay = level.paperConfig().entities.spawning.wanderingTrader.spawnDayLength;
            this.spawnChance = level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin;
        }
        if (level.getGameRules().get(GameRules.SPAWN_WANDERING_TRADERS)) {
            if (this.tickDelay - 1 <= 0) {
                this.tickDelay = level.paperConfig().entities.spawning.wanderingTrader.spawnMinuteLength;
                this.spawnDelay -= level.paperConfig().entities.spawning.wanderingTrader.spawnMinuteLength;
                if (this.spawnDelay <= 0) {
                    this.spawnDelay = level.paperConfig().entities.spawning.wanderingTrader.spawnDayLength;
                    final int i = this.spawnChance;
                    this.spawnChance = Mth.clamp(this.spawnChance + level.paperConfig().entities.spawning.wanderingTrader.spawnChanceFailureIncrement, level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin, level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMax);
                    if (this.random.nextInt(100) <= i && this.spawn(level)) {
                        this.spawnChance = level.paperConfig().entities.spawning.wanderingTrader.spawnChanceMin;
                    }
                }
            }
            else {
                --this.tickDelay;
            }
        }
    }
    
    private boolean spawn(final ServerLevel level) {
        final Player randomPlayer = level.getRandomPlayer();
        if (randomPlayer == null) {
            return true;
        }
        if (this.random.nextInt(10) != 0) {
            return false;
        }
        final BlockPos blockPos = randomPlayer.blockPosition();
        final int i = 48;
        final PoiManager poiManager = level.getPoiManager();
        final Optional<BlockPos> optional = poiManager.find(holder -> holder.is(PoiTypes.MEETING), blockPos3 -> true, blockPos, 48, PoiManager.Occupancy.ANY);
        final BlockPos blockPos2 = optional.orElse(blockPos);
        final BlockPos blockPos3 = this.findSpawnPositionNear(level, blockPos2, 48);
        if (blockPos3 != null && this.hasEnoughSpace(level, blockPos3)) {
            if (level.getBiome(blockPos3).is(BiomeTags.WITHOUT_WANDERING_TRADER_SPAWNS)) {
                return false;
            }
            final WanderingTrader wanderingTrader = EntityType.WANDERING_TRADER.spawn(level, trader -> trader.setDespawnDelay(48000), blockPos3, EntitySpawnReason.EVENT, false, false, CreatureSpawnEvent.SpawnReason.NATURAL);
            if (wanderingTrader != null) {
                for (int i2 = 0; i2 < 2; ++i2) {
                    this.tryToSpawnLlamaFor(level, wanderingTrader, 4);
                }
                this.serverLevelData.setWanderingTraderId(wanderingTrader.getUUID());
                wanderingTrader.setWanderTarget(blockPos2);
                wanderingTrader.setHomeTo(blockPos2, 16);
                return true;
            }
        }
        return false;
    }
    
    private void tryToSpawnLlamaFor(final ServerLevel level, final WanderingTrader trader, final int maxDistance) {
        final BlockPos blockPos = this.findSpawnPositionNear(level, trader.blockPosition(), maxDistance);
        if (blockPos != null) {
            final TraderLlama traderLlama = EntityType.TRADER_LLAMA.spawn(level, blockPos, EntitySpawnReason.EVENT, CreatureSpawnEvent.SpawnReason.NATURAL);
            if (traderLlama != null) {
                traderLlama.setLeashedTo(trader, true);
            }
        }
    }
    
    private BlockPos findSpawnPositionNear(final LevelReader level, final BlockPos pos, final int maxDistance) {
        BlockPos blockPos = null;
        final SpawnPlacementType placementType = SpawnPlacements.getPlacementType(EntityType.WANDERING_TRADER);
        for (int i = 0; i < 10; ++i) {
            final int i2 = pos.getX() + this.random.nextInt(maxDistance * 2) - maxDistance;
            final int i3 = pos.getZ() + this.random.nextInt(maxDistance * 2) - maxDistance;
            final int height = level.getHeight(Heightmap.Types.WORLD_SURFACE, i2, i3);
            final BlockPos blockPos2 = new BlockPos(i2, height, i3);
            if (placementType.isSpawnPositionOk(level, blockPos2, EntityType.WANDERING_TRADER)) {
                blockPos = blockPos2;
                break;
            }
        }
        return blockPos;
    }
    
    private boolean hasEnoughSpace(final BlockGetter level, final BlockPos pos) {
        for (final BlockPos blockPos : BlockPos.betweenClosed(pos, pos.offset(1, 2, 1))) {
            if (!level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
