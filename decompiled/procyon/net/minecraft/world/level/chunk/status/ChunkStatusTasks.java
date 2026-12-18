// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.status;

import com.mojang.logging.LogUtils;
import java.util.UUID;
import org.bukkit.event.entity.EntityRemoveEvent;
import java.util.Objects;
import io.papermc.paper.configuration.WorldConfiguration;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.SharedConstants;
import java.util.Set;
import java.util.EnumSet;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.server.level.ServerLevel;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.slf4j.Logger;

public class ChunkStatusTasks
{
    private static final Logger LOGGER;
    
    private static boolean isLighted(final ChunkAccess chunk) {
        return chunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT) && chunk.isLightCorrect();
    }
    
    static CompletableFuture<ChunkAccess> passThrough(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        return CompletableFuture.completedFuture(chunk);
    }
    
    static CompletableFuture<ChunkAccess> generateStructureStarts(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        final ServerLevel serverLevel = worldGenContext.level();
        if (serverLevel.serverLevelData.worldGenOptions().generateStructures()) {
            worldGenContext.generator().createStructures(serverLevel.registryAccess(), serverLevel.getChunkSource().getGeneratorState(), serverLevel.structureManager(), chunk, worldGenContext.structureManager(), serverLevel.dimension());
        }
        serverLevel.onStructureStartsAvailable(chunk);
        return CompletableFuture.completedFuture(chunk);
    }
    
    static CompletableFuture<ChunkAccess> loadStructureStarts(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        worldGenContext.level().onStructureStartsAvailable(chunk);
        return CompletableFuture.completedFuture(chunk);
    }
    
    static CompletableFuture<ChunkAccess> generateStructureReferences(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        final ServerLevel serverLevel = worldGenContext.level();
        final WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, step, chunk);
        worldGenContext.generator().createReferences(worldGenRegion, serverLevel.structureManager().forWorldGenRegion(worldGenRegion), chunk);
        return CompletableFuture.completedFuture(chunk);
    }
    
    static CompletableFuture<ChunkAccess> generateBiomes(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        final ServerLevel serverLevel = worldGenContext.level();
        final WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, step, chunk);
        return worldGenContext.generator().createBiomes(serverLevel.getChunkSource().randomState(), Blender.of(worldGenRegion), serverLevel.structureManager().forWorldGenRegion(worldGenRegion), chunk);
    }
    
    static CompletableFuture<ChunkAccess> generateNoise(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        final ServerLevel serverLevel = worldGenContext.level();
        final WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, step, chunk);
        return worldGenContext.generator().fillFromNoise(Blender.of(worldGenRegion), serverLevel.getChunkSource().randomState(), serverLevel.structureManager().forWorldGenRegion(worldGenRegion), chunk).thenApply(chunkAccess -> {
            if (chunkAccess instanceof final ProtoChunk protoChunk) {
                final BelowZeroRetrogen belowZeroRetrogen = protoChunk.getBelowZeroRetrogen();
                if (belowZeroRetrogen != null) {
                    BelowZeroRetrogen.replaceOldBedrock(protoChunk);
                    if (belowZeroRetrogen.hasBedrockHoles()) {
                        belowZeroRetrogen.applyBedrockMask(protoChunk);
                    }
                }
            }
            return chunkAccess;
        });
    }
    
    static CompletableFuture<ChunkAccess> generateSurface(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        final ServerLevel serverLevel = worldGenContext.level();
        final WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, step, chunk);
        worldGenContext.generator().buildSurface(worldGenRegion, serverLevel.structureManager().forWorldGenRegion(worldGenRegion), serverLevel.getChunkSource().randomState(), chunk);
        return CompletableFuture.completedFuture(chunk);
    }
    
    static CompletableFuture<ChunkAccess> generateCarvers(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        final ServerLevel serverLevel = worldGenContext.level();
        final WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, step, chunk);
        if (chunk instanceof final ProtoChunk protoChunk) {
            Blender.addAroundOldChunksCarvingMaskFilter(worldGenRegion, protoChunk);
        }
        worldGenContext.generator().applyCarvers(worldGenRegion, serverLevel.getSeed(), serverLevel.getChunkSource().randomState(), serverLevel.getBiomeManager(), serverLevel.structureManager().forWorldGenRegion(worldGenRegion), chunk);
        return CompletableFuture.completedFuture(chunk);
    }
    
    static CompletableFuture<ChunkAccess> generateFeatures(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        final ServerLevel serverLevel = worldGenContext.level();
        Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Heightmap.Types.OCEAN_FLOOR, Heightmap.Types.WORLD_SURFACE));
        final WorldGenRegion worldGenRegion = new WorldGenRegion(serverLevel, cache, step, chunk);
        if (!SharedConstants.DEBUG_DISABLE_FEATURES) {
            worldGenContext.generator().applyBiomeDecoration(worldGenRegion, chunk, serverLevel.structureManager().forWorldGenRegion(worldGenRegion));
        }
        Blender.generateBorderTicks(worldGenRegion, chunk);
        return CompletableFuture.completedFuture(chunk);
    }
    
    static CompletableFuture<ChunkAccess> initializeLight(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        final ThreadedLevelLightEngine threadedLevelLightEngine = worldGenContext.lightEngine();
        chunk.initializeLightSources();
        ((ProtoChunk)chunk).setLightEngine(threadedLevelLightEngine);
        final boolean isLighted = isLighted(chunk);
        return threadedLevelLightEngine.initializeLight(chunk, isLighted);
    }
    
    static CompletableFuture<ChunkAccess> light(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        final boolean isLighted = isLighted(chunk);
        return worldGenContext.lightEngine().lightChunk(chunk, isLighted);
    }
    
    static CompletableFuture<ChunkAccess> generateSpawn(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        if (!chunk.isUpgrading()) {
            worldGenContext.generator().spawnOriginalMobs(new WorldGenRegion(worldGenContext.level(), cache, step, chunk));
        }
        return CompletableFuture.completedFuture(chunk);
    }
    
    static CompletableFuture<ChunkAccess> full(final WorldGenContext worldGenContext, final ChunkStep step, final StaticCache2D<GenerationChunkHolder> cache, final ChunkAccess chunk) {
        final ChunkPos pos = chunk.getPos();
        final GenerationChunkHolder generationChunkHolder = cache.get(pos.x, pos.z);
        return (CompletableFuture<ChunkAccess>)CompletableFuture.supplyAsync(() -> {
            final ProtoChunk protoChunk = (ProtoChunk)chunk;
            final ServerLevel serverLevel = worldGenContext.level();
            LevelChunk wrapped;
            if (protoChunk instanceof final ImposterProtoChunk imposterProtoChunk) {
                wrapped = imposterProtoChunk.getWrapped();
            }
            else {
                wrapped = new LevelChunk(serverLevel, protoChunk, chunk1 -> {
                    try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(chunk.problemPath(), ChunkStatusTasks.LOGGER)) {
                        postLoadProtoChunk(serverLevel, TagValueInput.create(scopedCollector, serverLevel.registryAccess(), protoChunk.getEntities()), protoChunk.getPos());
                    }
                    return;
                });
                generationChunkHolder.replaceProtoChunk(new ImposterProtoChunk(wrapped, false));
            }
            wrapped.chunkFullStatus = generationChunkHolder.getFullStatus();
            wrapped.runPostLoad();
            wrapped.setLoaded(true);
            wrapped.registerAllBlockEntitiesAfterLevelLoad();
            wrapped.registerTickContainerInLevel(serverLevel);
            wrapped.setUnsavedListener(worldGenContext.unsavedListener());
            return wrapped;
        }, worldGenContext.mainThreadExecutor());
    }
    
    public static void postLoadProtoChunk(final ServerLevel level, final ValueInput.ValueInputList input, final ChunkPos pos) {
        if (!input.isEmpty()) {
            level.addWorldGenChunkEntities(EntityType.loadEntitiesRecursive(input, level, EntitySpawnReason.LOAD).filter(entity -> !checkDupeUUID(level, entity)), pos);
        }
    }
    
    public static boolean checkDupeUUID(final ServerLevel level, final Entity entity) {
        final WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode mode = level.paperConfig().entities.spawning.duplicateUuid.mode;
        if (mode != WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.WARN && mode != WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.DELETE && mode != WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.SAFE_REGEN) {
            return false;
        }
        final Entity other = level.getEntity(entity.getUUID());
        if (other == null || other == entity) {
            return false;
        }
        if (mode == WorldConfiguration.Entities.Spawning.DuplicateUUID.DuplicateUUIDMode.SAFE_REGEN && other != null && !other.isRemoved() && Objects.equals(other.getEncodeId(), entity.getEncodeId()) && entity.getBukkitEntity().getLocation().distance(other.getBukkitEntity().getLocation()) < level.paperConfig().entities.spawning.duplicateUuid.safeRegenDeleteRange) {
            entity.discard(null);
            return true;
        }
        if (!other.isRemoved()) {
            switch (mode) {
                case SAFE_REGEN: {
                    entity.setUUID(UUID.randomUUID());
                    break;
                }
                case DELETE: {
                    entity.discard(EntityRemoveEvent.Cause.DISCARD);
                    return true;
                }
            }
        }
        return false;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
