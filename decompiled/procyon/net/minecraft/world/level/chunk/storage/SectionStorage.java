// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import com.mojang.serialization.OptionalDynamic;
import java.util.function.Consumer;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.nbt.Tag;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.SharedConstants;
import java.util.Objects;
import com.google.common.collect.Maps;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.Util;
import net.minecraft.core.SectionPos;
import java.util.Iterator;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.LongIterator;
import net.minecraft.world.level.ChunkPos;
import java.util.function.BooleanSupplier;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.core.RegistryAccess;
import java.util.function.BiFunction;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import java.util.Optional;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.chunk_system.level.storage.ChunkSystemSectionStorage;

public class SectionStorage<R, P> implements AutoCloseable, ChunkSystemSectionStorage
{
    static final Logger LOGGER;
    private static final String SECTIONS_TAG = "Sections";
    private final Long2ObjectMap<Optional<R>> storage;
    private final LongLinkedOpenHashSet dirtyChunks;
    private final Codec<P> codec;
    private final Function<R, P> packer;
    private final BiFunction<P, Runnable, R> unpacker;
    private final Function<Runnable, R> factory;
    private final RegistryAccess registryAccess;
    private final ChunkIOErrorReporter errorReporter;
    protected final LevelHeightAccessor levelHeightAccessor;
    private final LongSet loadedChunks;
    private final Long2ObjectMap<CompletableFuture<Optional<PackedChunk<P>>>> pendingLoads;
    private final Object loadLock;
    private final RegionFileStorage regionStorage;
    
    @Override
    public final RegionFileStorage moonrise$getRegionStorage() {
        return this.regionStorage;
    }
    
    @Override
    public void moonrise$close() throws IOException {
    }
    
    public SectionStorage(final SimpleRegionStorage simpleRegionStorage, final Codec<P> codec, final Function<R, P> packer, final BiFunction<P, Runnable, R> unpacker, final Function<Runnable, R> factory, final RegistryAccess registryAccess, final ChunkIOErrorReporter errorReporter, final LevelHeightAccessor levelHeightAccessor) {
        this.storage = new Long2ObjectOpenHashMap<Optional<R>>();
        this.dirtyChunks = new LongLinkedOpenHashSet();
        this.loadedChunks = new LongOpenHashSet();
        this.pendingLoads = new Long2ObjectOpenHashMap<CompletableFuture<Optional<PackedChunk<P>>>>();
        this.loadLock = new Object();
        this.codec = codec;
        this.packer = packer;
        this.unpacker = unpacker;
        this.factory = factory;
        this.registryAccess = registryAccess;
        this.errorReporter = errorReporter;
        this.levelHeightAccessor = levelHeightAccessor;
        this.regionStorage = simpleRegionStorage.moonrise$getRegionStorage();
    }
    
    protected void tick(final BooleanSupplier aheadOfTime) {
        final LongIterator longIterator = this.dirtyChunks.iterator();
        while (longIterator.hasNext() && aheadOfTime.getAsBoolean()) {
            final ChunkPos chunkPos = new ChunkPos(longIterator.nextLong());
            longIterator.remove();
            this.writeChunk(chunkPos);
        }
        this.unpackPendingLoads();
    }
    
    private void unpackPendingLoads() {
        synchronized (this.loadLock) {
            final Iterator<Long2ObjectMap.Entry<CompletableFuture<Optional<PackedChunk<P>>>>> iterator = Long2ObjectMaps.fastIterator(this.pendingLoads);
            while (iterator.hasNext()) {
                final Long2ObjectMap.Entry<CompletableFuture<Optional<PackedChunk<P>>>> entry = iterator.next();
                final Optional<PackedChunk<P>> optional = entry.getValue().getNow(null);
                if (optional != null) {
                    final long longKey = entry.getLongKey();
                    this.unpackChunk(new ChunkPos(longKey), optional.orElse(null));
                    iterator.remove();
                    this.loadedChunks.add(longKey);
                }
            }
        }
    }
    
    public void flushAll() {
        if (!this.dirtyChunks.isEmpty()) {
            this.dirtyChunks.forEach(l -> this.writeChunk(new ChunkPos(l)));
            this.dirtyChunks.clear();
        }
    }
    
    public boolean hasWork() {
        return !this.dirtyChunks.isEmpty();
    }
    
    public Optional<R> get(final long sectionKey) {
        return this.storage.get(sectionKey);
    }
    
    public Optional<R> getOrLoad(final long sectionKey) {
        if (this.outsideStoredRange(sectionKey)) {
            return Optional.empty();
        }
        Optional<R> optional = this.get(sectionKey);
        if (optional != null) {
            return optional;
        }
        this.unpackChunk(SectionPos.of(sectionKey).chunk());
        optional = this.get(sectionKey);
        if (optional == null) {
            throw Util.pauseInIde(new IllegalStateException());
        }
        return optional;
    }
    
    protected boolean outsideStoredRange(final long sectionKey) {
        final int blockPosY = SectionPos.sectionToBlockCoord(SectionPos.y(sectionKey));
        return this.levelHeightAccessor.isOutsideBuildHeight(blockPosY);
    }
    
    protected R getOrCreate(final long sectionKey) {
        if (this.outsideStoredRange(sectionKey)) {
            throw Util.pauseInIde(new IllegalArgumentException("sectionPos out of bounds"));
        }
        final Optional<R> orLoad = this.getOrLoad(sectionKey);
        if (orLoad.isPresent()) {
            return orLoad.get();
        }
        final R object = this.factory.apply(() -> this.setDirty(sectionKey));
        this.storage.put(sectionKey, Optional.of(object));
        return object;
    }
    
    public CompletableFuture<?> prefetch(final ChunkPos pos) {
        synchronized (this.loadLock) {
            final long packedChunkPos = pos.toLong();
            return this.loadedChunks.contains(packedChunkPos) ? CompletableFuture.completedFuture((Optional<PackedChunk<P>>)null) : this.pendingLoads.computeIfAbsent(packedChunkPos, l -> this.tryRead(pos));
        }
    }
    
    private void unpackChunk(final ChunkPos pos) {
        final long packedChunkPos = pos.toLong();
        final CompletableFuture<Optional<PackedChunk<P>>> completableFuture;
        synchronized (this.loadLock) {
            if (!this.loadedChunks.add(packedChunkPos)) {
                return;
            }
            completableFuture = this.pendingLoads.computeIfAbsent(packedChunkPos, l -> this.tryRead(pos));
        }
        this.unpackChunk(pos, completableFuture.join().orElse(null));
        synchronized (this.loadLock) {
            this.pendingLoads.remove(packedChunkPos);
        }
    }
    
    private CompletableFuture<Optional<PackedChunk<P>>> tryRead(final ChunkPos chunkPos) {
        throw new IllegalStateException("Only chunk system can write state, offending class:" + this.getClass().getName());
    }
    
    private void unpackChunk(final ChunkPos pos, final PackedChunk<P> packedChunk) {
        throw new IllegalStateException("Only chunk system can load in state, offending class:" + this.getClass().getName());
    }
    
    private void writeChunk(final ChunkPos pos) {
        throw new IllegalStateException("Only chunk system can write state, offending class:" + this.getClass().getName());
    }
    
    private <T> Dynamic<T> writeChunk(final ChunkPos pos, final DynamicOps<T> ops) {
        final Map<T, T> map = (Map<T, T>)Maps.newHashMap();
        for (int sectionY = this.levelHeightAccessor.getMinSectionY(); sectionY <= this.levelHeightAccessor.getMaxSectionY(); ++sectionY) {
            final long key = getKey(pos, sectionY);
            final Optional<R> optional = this.storage.get(key);
            if (optional != null && !optional.isEmpty()) {
                final DataResult<T> dataResult = this.codec.encodeStart(ops, this.packer.apply(optional.get()));
                final String string = Integer.toString(sectionY);
                final DataResult<T> dataResult2 = dataResult;
                final Logger logger = SectionStorage.LOGGER;
                Objects.requireNonNull(logger);
                dataResult2.resultOrPartial(logger::error).ifPresent(object -> map.put(ops.createString(string), object));
            }
        }
        return new Dynamic<T>(ops, ops.createMap(ImmutableMap.of(ops.createString("Sections"), ops.createMap(map), ops.createString("DataVersion"), ops.createInt(SharedConstants.getCurrentVersion().dataVersion().version()))));
    }
    
    private static long getKey(final ChunkPos chunkPos, final int sectionY) {
        return SectionPos.asLong(chunkPos.x, sectionY, chunkPos.z);
    }
    
    protected void onSectionLoad(final long sectionKey) {
    }
    
    public void setDirty(final long sectionPos) {
        final Optional<R> optional = this.storage.get(sectionPos);
        if (optional != null && !optional.isEmpty()) {
            this.dirtyChunks.add(ChunkPos.asLong(SectionPos.x(sectionPos), SectionPos.z(sectionPos)));
        }
        else {
            SectionStorage.LOGGER.warn("No data for position: {}", SectionPos.of(sectionPos));
        }
    }
    
    public void flush(final ChunkPos chunkPos) {
        if (this.dirtyChunks.remove(chunkPos.toLong())) {
            this.writeChunk(chunkPos);
        }
    }
    
    @Override
    public void close() throws IOException {
        this.moonrise$close();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record PackedChunk<T>(Int2ObjectMap<T> sectionsByY, boolean versionChanged) {
        public static <T> PackedChunk<T> parse(final Codec<T> codec, final DynamicOps<Tag> ops, final Tag value, final SimpleRegionStorage simpleRegionStorage, final LevelHeightAccessor level) {
            final Dynamic<Tag> dynamic = new Dynamic<Tag>(ops, value);
            final Dynamic<Tag> dynamic2 = simpleRegionStorage.upgradeChunkTag(dynamic, 1945);
            final boolean flag = dynamic != dynamic2;
            final OptionalDynamic<Tag> optionalDynamic = dynamic2.get("Sections");
            final Int2ObjectMap<T> map = new Int2ObjectOpenHashMap<T>();
            for (int sectionY = level.getMinSectionY(); sectionY <= level.getMaxSectionY(); ++sectionY) {
                final Optional<T> optional = optionalDynamic.get(Integer.toString(sectionY)).result().flatMap(dynamic2 -> {
                    codec.parse(dynamic2);
                    final Logger logger = SectionStorage.LOGGER;
                    Objects.requireNonNull(logger);
                    final DataResult dataResult;
                    return dataResult.resultOrPartial(logger::error);
                });
                if (optional.isPresent()) {
                    map.put(sectionY, optional.get());
                }
            }
            return new PackedChunk<T>(map, flag);
        }
    }
}
