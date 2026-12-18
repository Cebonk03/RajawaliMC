// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.npc;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.CustomSpawner;

public class CatSpawner implements CustomSpawner
{
    private static final int TICK_DELAY = 1200;
    private int nextTick;
    
    @Override
    public void tick(final ServerLevel level, final boolean spawnEnemies) {
        --this.nextTick;
        if (this.nextTick <= 0) {
            this.nextTick = 1200;
            final Player randomPlayer = level.getRandomPlayer();
            if (randomPlayer != null) {
                final RandomSource randomSource = level.random;
                final int i = (8 + randomSource.nextInt(24)) * (randomSource.nextBoolean() ? -1 : 1);
                final int i2 = (8 + randomSource.nextInt(24)) * (randomSource.nextBoolean() ? -1 : 1);
                final BlockPos blockPos = randomPlayer.blockPosition().offset(i, 0, i2);
                final int i3 = 10;
                if (level.hasChunksAt(blockPos.getX() - 10, blockPos.getZ() - 10, blockPos.getX() + 10, blockPos.getZ() + 10) && SpawnPlacements.isSpawnPositionOk(EntityType.CAT, level, blockPos)) {
                    if (level.isCloseToVillage(blockPos, 2)) {
                        this.spawnInVillage(level, blockPos);
                    }
                    else if (level.structureManager().getStructureWithPieceAt(blockPos, StructureTags.CATS_SPAWN_IN).isValid()) {
                        this.spawnInHut(level, blockPos);
                    }
                }
            }
        }
    }
    
    private void spawnInVillage(final ServerLevel level, final BlockPos pos) {
        final int i = 48;
        if (level.getPoiManager().getCountInRange(holder -> holder.is(PoiTypes.HOME), pos, 48, PoiManager.Occupancy.IS_OCCUPIED) > 4L) {
            final List<Cat> entitiesOfClass = level.getEntitiesOfClass(Cat.class, new AABB(pos).inflate(48.0, 8.0, 48.0));
            if (entitiesOfClass.size() < 5) {
                this.spawnCat(pos, level, false);
            }
        }
    }
    
    private void spawnInHut(final ServerLevel level, final BlockPos pos) {
        final int i = 16;
        final List<Cat> entitiesOfClass = level.getEntitiesOfClass(Cat.class, new AABB(pos).inflate(16.0, 8.0, 16.0));
        if (entitiesOfClass.isEmpty()) {
            this.spawnCat(pos, level, true);
        }
    }
    
    private void spawnCat(final BlockPos pos, final ServerLevel level, final boolean persistent) {
        final Cat cat = EntityType.CAT.create(level, EntitySpawnReason.NATURAL);
        if (cat != null) {
            cat.snapTo(pos, 0.0f, 0.0f);
            cat.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, null);
            if (persistent) {
                cat.setPersistenceRequired();
            }
            level.addFreshEntityWithPassengers(cat);
        }
    }
}
