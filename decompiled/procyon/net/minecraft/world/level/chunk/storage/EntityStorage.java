// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import java.util.AbstractList;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.Map;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.TagValueOutput;
import java.util.function.BiFunction;
import java.util.HashMap;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.storage.ValueInput;
import java.util.Optional;
import java.util.function.Function;
import java.util.List;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.entity.ChunkEntities;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.ChunkPos;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.concurrent.Executor;
import net.minecraft.util.thread.ConsecutiveExecutor;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityPersistentStorage;

public class EntityStorage implements EntityPersistentStorage<Entity>
{
    private static final Logger LOGGER;
    private static final String ENTITIES_TAG = "Entities";
    private static final String POSITION_TAG = "Position";
    public final ServerLevel level;
    private final SimpleRegionStorage simpleRegionStorage;
    private final LongSet emptyChunks;
    public final ConsecutiveExecutor entityDeserializerQueue;
    
    public EntityStorage(final SimpleRegionStorage simpleRegionStorage, final ServerLevel level, final Executor executor) {
        this.emptyChunks = new LongOpenHashSet();
        this.simpleRegionStorage = simpleRegionStorage;
        this.level = level;
        this.entityDeserializerQueue = new ConsecutiveExecutor(executor, "entity-deserializer");
    }
    
    @Override
    public CompletableFuture<ChunkEntities<Entity>> loadEntities(final ChunkPos pos) {
        if (this.emptyChunks.contains(pos.toLong())) {
            return CompletableFuture.completedFuture(emptyChunk(pos));
        }
        final CompletableFuture<Optional<CompoundTag>> completableFuture = this.simpleRegionStorage.read(pos);
        this.reportLoadFailureIfPresent(completableFuture, pos);
        final CompletableFuture<Optional<CompoundTag>> completableFuture2 = completableFuture;
        final Function<Object, ChunkEntities<Entity>> fn = entitiesTag -> {
            if (entitiesTag.isEmpty()) {
                this.emptyChunks.add(pos.toLong());
                return emptyChunk(pos);
            }
            else {
                try {
                    final ChunkPos chunkPos = entitiesTag.get().read("Position", ChunkPos.CODEC).orElseThrow();
                    if (!Objects.equals(pos, chunkPos)) {
                        EntityStorage.LOGGER.error("Chunk file at {} is in the wrong location. (Expected {}, got {})", pos, pos, chunkPos);
                        this.level.getServer().reportMisplacedChunk(chunkPos, pos, this.simpleRegionStorage.storageInfo());
                    }
                }
                catch (final Exception var11) {
                    EntityStorage.LOGGER.warn("Failed to parse chunk {} position info", pos, var11);
                    this.level.getServer().reportChunkLoadFailure(var11, this.simpleRegionStorage.storageInfo(), pos);
                }
                final CompoundTag compoundTag = this.simpleRegionStorage.upgradeChunkTag(entitiesTag.get(), -1);
                ChunkEntities var12;
                try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(ChunkAccess.problemPath(pos), EntityStorage.LOGGER)) {
                    final ValueInput valueInput = TagValueInput.create(scopedCollector, this.level.registryAccess(), compoundTag);
                    final ValueInput.ValueInputList valueInputList = valueInput.childrenListOrEmpty("Entities");
                    final List<Entity> list = EntityType.loadEntitiesRecursive(valueInputList, this.level, EntitySpawnReason.LOAD).toList();
                    var12 = new ChunkEntities(pos, (List<T>)list);
                }
                return var12;
            }
        };
        final ConsecutiveExecutor entityDeserializerQueue = this.entityDeserializerQueue;
        Objects.requireNonNull(entityDeserializerQueue);
        return (CompletableFuture<ChunkEntities<Entity>>)completableFuture2.thenApplyAsync((Function<? super Optional<CompoundTag>, ?>)fn, entityDeserializerQueue::schedule);
    }
    
    private static ChunkEntities<Entity> emptyChunk(final ChunkPos pos) {
        return new ChunkEntities<Entity>(pos, List.of());
    }
    
    @Override
    public void storeEntities(final ChunkEntities<Entity> entities) {
        final ChunkPos pos = entities.getPos();
        if (entities.isEmpty()) {
            if (this.emptyChunks.add(pos.toLong())) {
                this.reportSaveFailureIfPresent(this.simpleRegionStorage.write(pos, IOWorker.STORE_EMPTY), pos);
            }
        }
        else {
            try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(ChunkAccess.problemPath(pos), EntityStorage.LOGGER)) {
                final ListTag listTag = new ListTag();
                final Map<EntityType<?>, Integer> savedEntityCounts = new HashMap<EntityType<?>, Integer>();
                entities.getEntities().forEach(entity -> {
                    final EntityType<?> entityType = entity.getType();
                    final int saveLimit = this.level.paperConfig().chunks.entityPerChunkSaveLimit.getOrDefault(entityType, -1);
                    if (saveLimit > -1) {
                        if (savedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                            return;
                        }
                        else {
                            savedEntityCounts.merge(entityType, 1, Integer::sum);
                        }
                    }
                    final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector.forChild(entity.problemPath()), entity.registryAccess());
                    if (entity.save(tagValueOutput)) {
                        final CompoundTag compoundTag2 = tagValueOutput.buildResult();
                        ((AbstractList<CompoundTag>)listTag).add(compoundTag2);
                    }
                    return;
                });
                final CompoundTag compoundTag = NbtUtils.addCurrentDataVersion(new CompoundTag());
                compoundTag.put("Entities", listTag);
                compoundTag.store("Position", ChunkPos.CODEC, pos);
                this.reportSaveFailureIfPresent(this.simpleRegionStorage.write(pos, compoundTag), pos);
                this.emptyChunks.remove(pos.toLong());
            }
        }
    }
    
    private void reportSaveFailureIfPresent(final CompletableFuture<?> future, final ChunkPos pos) {
        future.exceptionally(throwable -> {
            EntityStorage.LOGGER.error("Failed to store entity chunk {}", pos, throwable);
            this.level.getServer().reportChunkSaveFailure(throwable, this.simpleRegionStorage.storageInfo(), pos);
            return null;
        });
    }
    
    private void reportLoadFailureIfPresent(final CompletableFuture<?> future, final ChunkPos pos) {
        future.exceptionally(throwable -> {
            EntityStorage.LOGGER.error("Failed to load entity chunk {}", pos, throwable);
            this.level.getServer().reportChunkLoadFailure(throwable, this.simpleRegionStorage.storageInfo(), pos);
            return null;
        });
    }
    
    @Override
    public void flush(final boolean synchronize) {
        this.simpleRegionStorage.synchronize(synchronize).join();
        this.entityDeserializerQueue.runAll();
    }
    
    @Override
    public void close() throws IOException {
        this.simpleRegionStorage.close();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
