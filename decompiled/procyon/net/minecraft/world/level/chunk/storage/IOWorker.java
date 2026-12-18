// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import com.mojang.logging.LogUtils;
import net.minecraft.util.Unit;
import java.io.IOException;
import net.minecraft.util.thread.StrictQueue;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.function.Function;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.TagType;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.nbt.visitors.CollectFields;
import java.util.concurrent.Executor;
import net.minecraft.util.Util;
import java.util.LinkedHashMap;
import java.nio.file.Path;
import java.util.BitSet;
import java.util.concurrent.CompletableFuture;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import net.minecraft.world.level.ChunkPos;
import java.util.SequencedMap;
import net.minecraft.util.thread.PriorityConsecutiveExecutor;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import net.minecraft.nbt.CompoundTag;
import java.util.function.Supplier;

public class IOWorker implements ChunkScanAccess, AutoCloseable
{
    public static final Supplier<CompoundTag> STORE_EMPTY;
    private static final Logger LOGGER;
    private final AtomicBoolean shutdownRequested;
    private final PriorityConsecutiveExecutor consecutiveExecutor;
    public final RegionFileStorage storage;
    private final SequencedMap<ChunkPos, PendingStore> pendingWrites;
    private final Long2ObjectLinkedOpenHashMap<CompletableFuture<BitSet>> regionCacheForBlender;
    private static final int REGION_CACHE_SIZE = 1024;
    
    protected IOWorker(final RegionStorageInfo info, final Path folder, final boolean sync) {
        this.shutdownRequested = new AtomicBoolean();
        this.pendingWrites = new LinkedHashMap<ChunkPos, PendingStore>();
        this.regionCacheForBlender = new Long2ObjectLinkedOpenHashMap<CompletableFuture<BitSet>>();
        this.storage = new RegionFileStorage(info, folder, sync);
        this.consecutiveExecutor = new PriorityConsecutiveExecutor(Priority.values().length, (Executor)Util.ioPool(), "IOWorker-" + info.type());
    }
    
    public boolean isOldChunkAround(final ChunkPos chunkPos, final int radius) {
        final ChunkPos chunkPos2 = new ChunkPos(chunkPos.x - radius, chunkPos.z - radius);
        final ChunkPos chunkPos3 = new ChunkPos(chunkPos.x + radius, chunkPos.z + radius);
        for (int regionX = chunkPos2.getRegionX(); regionX <= chunkPos3.getRegionX(); ++regionX) {
            for (int regionZ = chunkPos2.getRegionZ(); regionZ <= chunkPos3.getRegionZ(); ++regionZ) {
                final BitSet bitSet = this.getOrCreateOldDataForRegion(regionX, regionZ).join();
                if (!bitSet.isEmpty()) {
                    final ChunkPos chunkPos4 = ChunkPos.minFromRegion(regionX, regionZ);
                    final int max = Math.max(chunkPos2.x - chunkPos4.x, 0);
                    final int max2 = Math.max(chunkPos2.z - chunkPos4.z, 0);
                    final int min = Math.min(chunkPos3.x - chunkPos4.x, 31);
                    final int min2 = Math.min(chunkPos3.z - chunkPos4.z, 31);
                    for (int i = max; i <= min; ++i) {
                        for (int i2 = max2; i2 <= min2; ++i2) {
                            final int i3 = i2 * 32 + i;
                            if (bitSet.get(i3)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
    
    private CompletableFuture<BitSet> getOrCreateOldDataForRegion(final int chunkX, final int chunkZ) {
        final long packedChunkPos = ChunkPos.asLong(chunkX, chunkZ);
        synchronized (this.regionCacheForBlender) {
            CompletableFuture<BitSet> completableFuture = this.regionCacheForBlender.getAndMoveToFirst(packedChunkPos);
            if (completableFuture == null) {
                completableFuture = this.createOldDataForRegion(chunkX, chunkZ);
                this.regionCacheForBlender.putAndMoveToFirst(packedChunkPos, completableFuture);
                if (this.regionCacheForBlender.size() > 1024) {
                    this.regionCacheForBlender.removeLast();
                }
            }
            return completableFuture;
        }
    }
    
    private CompletableFuture<BitSet> createOldDataForRegion(final int chunkX, final int chunkZ) {
        return CompletableFuture.supplyAsync(() -> {
            final ChunkPos chunkPos = ChunkPos.minFromRegion(chunkX, chunkZ);
            final ChunkPos chunkPos2 = ChunkPos.maxFromRegion(chunkX, chunkZ);
            final BitSet bitSet = new BitSet();
            ChunkPos.rangeClosed(chunkPos, chunkPos2).forEach(currentChunk -> {
                new CollectFields(new FieldSelector[] { new FieldSelector(IntTag.TYPE, "DataVersion"), new FieldSelector(CompoundTag.TYPE, "blending_data") });
                final CollectFields collectFields2;
                final CollectFields collectFields = collectFields2;
                try {
                    this.scanChunk(currentChunk, collectFields).join();
                }
                catch (final Exception var7) {
                    IOWorker.LOGGER.warn("Failed to scan chunk {}", currentChunk, var7);
                    return;
                }
                final Tag patt0$temp = collectFields.getResult();
                if (patt0$temp instanceof final CompoundTag compoundTag) {
                    if (this.isOldChunk(compoundTag)) {
                        final int i = currentChunk.getRegionLocalZ() * 32 + currentChunk.getRegionLocalX();
                        bitSet.set(i);
                    }
                }
                return;
            });
            return bitSet;
        }, Util.backgroundExecutor());
    }
    
    private boolean isOldChunk(final CompoundTag chunkData) {
        return chunkData.getIntOr("DataVersion", 0) < 4295 || chunkData.getCompound("blending_data").isPresent();
    }
    
    public CompletableFuture<Void> store(final ChunkPos chunkPos, final CompoundTag chunkData) {
        return this.store(chunkPos, () -> chunkData);
    }
    
    public CompletableFuture<Void> store(final ChunkPos chunkPos, final Supplier<CompoundTag> dataSupplier) {
        return this.submitTask(() -> {
            final CompoundTag compoundTag = dataSupplier.get();
            final PendingStore pendingStore = this.pendingWrites.computeIfAbsent(chunkPos, chunkPos1 -> new PendingStore(compoundTag));
            pendingStore.data = compoundTag;
            return pendingStore.result;
        }).thenCompose((Function<? super CompletableFuture<Void>, ? extends CompletionStage<Void>>)Function.identity());
    }
    
    public CompletableFuture<Optional<CompoundTag>> loadAsync(final ChunkPos chunkPos) {
        return this.submitThrowingTask(() -> {
            final PendingStore pendingStore = this.pendingWrites.get(chunkPos);
            if (pendingStore != null) {
                return Optional.ofNullable(pendingStore.copyData());
            }
            else {
                try {
                    final CompoundTag compoundTag = this.storage.read(chunkPos);
                    return Optional.ofNullable(compoundTag);
                }
                catch (final Exception var4) {
                    IOWorker.LOGGER.warn("Failed to read chunk {}", chunkPos, var4);
                    throw var4;
                }
            }
        });
    }
    
    public CompletableFuture<Void> synchronize(final boolean flushStorage) {
        final CompletableFuture<Void> completableFuture = this.submitTask(() -> CompletableFuture.allOf((CompletableFuture<?>[])this.pendingWrites.values().stream().map(pendingStore -> pendingStore.result).toArray(CompletableFuture[]::new))).thenCompose((Function<? super CompletableFuture<Void>, ? extends CompletionStage<Void>>)Function.identity());
        return flushStorage ? completableFuture.thenCompose(_void -> this.submitThrowingTask(() -> {
            try {
                this.storage.flush();
                return null;
            }
            catch (final Exception var2x) {
                IOWorker.LOGGER.warn("Failed to synchronize chunks", var2x);
                throw var2x;
            }
        })) : completableFuture.thenCompose(_void -> this.submitTask(() -> null));
    }
    
    @Override
    public CompletableFuture<Void> scanChunk(final ChunkPos chunkPos, final StreamTagVisitor visitor) {
        return this.submitThrowingTask(() -> {
            try {
                final PendingStore pendingStore = this.pendingWrites.get(chunkPos);
                if (pendingStore != null) {
                    if (pendingStore.data != null) {
                        pendingStore.data.acceptAsRoot(visitor);
                    }
                }
                else {
                    this.storage.scanChunk(chunkPos, visitor);
                }
                return null;
            }
            catch (final Exception var4) {
                IOWorker.LOGGER.warn("Failed to bulk scan chunk {}", chunkPos, var4);
                throw var4;
            }
        });
    }
    
    private <T> CompletableFuture<T> submitThrowingTask(final ThrowingSupplier<T> task) {
        return this.consecutiveExecutor.scheduleWithResult(Priority.FOREGROUND.ordinal(), completableFuture -> {
            if (!this.shutdownRequested.get()) {
                try {
                    completableFuture.complete(task.get());
                }
                catch (final Exception var4) {
                    completableFuture.completeExceptionally(var4);
                }
            }
            this.tellStorePending();
        });
    }
    
    private <T> CompletableFuture<T> submitTask(final Supplier<T> task) {
        return this.consecutiveExecutor.scheduleWithResult(Priority.FOREGROUND.ordinal(), completableFuture -> {
            if (!this.shutdownRequested.get()) {
                completableFuture.complete(task.get());
            }
            this.tellStorePending();
        });
    }
    
    private void storePendingChunk() {
        final Map.Entry<ChunkPos, PendingStore> entry = this.pendingWrites.pollFirstEntry();
        if (entry != null) {
            this.runStore(entry.getKey(), entry.getValue());
            this.tellStorePending();
        }
    }
    
    private void tellStorePending() {
        this.consecutiveExecutor.schedule(new StrictQueue.RunnableWithPriority(Priority.BACKGROUND.ordinal(), this::storePendingChunk));
    }
    
    private void runStore(final ChunkPos chunkPos, final PendingStore pendingStore) {
        try {
            this.storage.write(chunkPos, pendingStore.data);
            pendingStore.result.complete(null);
        }
        catch (final Exception var4) {
            IOWorker.LOGGER.error("Failed to store chunk {}", chunkPos, var4);
            pendingStore.result.completeExceptionally(var4);
        }
    }
    
    @Override
    public void close() throws IOException {
        if (this.shutdownRequested.compareAndSet(false, true)) {
            this.waitForShutdown();
            this.consecutiveExecutor.close();
            try {
                this.storage.close();
            }
            catch (final Exception var2) {
                IOWorker.LOGGER.error("Failed to close storage", var2);
            }
        }
    }
    
    private void waitForShutdown() {
        this.consecutiveExecutor.scheduleWithResult(Priority.SHUTDOWN.ordinal(), completableFuture -> completableFuture.complete(Unit.INSTANCE)).join();
    }
    
    public RegionStorageInfo storageInfo() {
        return this.storage.info();
    }
    
    static {
        STORE_EMPTY = (() -> null);
        LOGGER = LogUtils.getLogger();
    }
    
    static class PendingStore
    {
        CompoundTag data;
        final CompletableFuture<Void> result;
        
        public PendingStore(final CompoundTag data) {
            this.result = new CompletableFuture<Void>();
            this.data = data;
        }
        
        CompoundTag copyData() {
            final CompoundTag compoundTag = this.data;
            return (compoundTag == null) ? null : compoundTag.copy();
        }
    }
    
    enum Priority
    {
        FOREGROUND, 
        BACKGROUND, 
        SHUTDOWN;
    }
    
    @FunctionalInterface
    interface ThrowingSupplier<T>
    {
        T get() throws Exception;
    }
}
