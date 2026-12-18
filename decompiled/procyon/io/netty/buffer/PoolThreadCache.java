// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.buffer;

import io.netty.util.internal.logging.InternalLoggerFactory;
import java.util.List;
import java.util.ArrayList;
import io.netty.util.internal.ObjectUtil;
import java.util.concurrent.atomic.AtomicBoolean;
import java.nio.ByteBuffer;
import io.netty.util.internal.logging.InternalLogger;

final class PoolThreadCache
{
    private static final InternalLogger logger;
    private static final int INTEGER_SIZE_MINUS_ONE = 31;
    final PoolArena<byte[]> heapArena;
    final PoolArena<ByteBuffer> directArena;
    private final PoolThreadCache.MemoryRegionCache<byte[]>[] smallSubPageHeapCaches;
    private final PoolThreadCache.MemoryRegionCache<ByteBuffer>[] smallSubPageDirectCaches;
    private final PoolThreadCache.MemoryRegionCache<byte[]>[] normalHeapCaches;
    private final PoolThreadCache.MemoryRegionCache<ByteBuffer>[] normalDirectCaches;
    private final int freeSweepAllocationThreshold;
    private final AtomicBoolean freed;
    private final PoolThreadCache.FreeOnFinalize freeOnFinalize;
    private int allocations;
    
    PoolThreadCache(final PoolArena<byte[]> heapArena, final PoolArena<ByteBuffer> directArena, final int smallCacheSize, final int normalCacheSize, final int maxCachedBufferCapacity, final int freeSweepAllocationThreshold, final boolean useFinalizer) {
        this.freed = new AtomicBoolean();
        ObjectUtil.checkPositiveOrZero(maxCachedBufferCapacity, "maxCachedBufferCapacity");
        this.freeSweepAllocationThreshold = freeSweepAllocationThreshold;
        this.heapArena = heapArena;
        this.directArena = directArena;
        if (directArena != null) {
            this.smallSubPageDirectCaches = createSubPageCaches(smallCacheSize, directArena.sizeClass.nSubpages);
            this.normalDirectCaches = createNormalCaches(normalCacheSize, maxCachedBufferCapacity, directArena);
            directArena.numThreadCaches.getAndIncrement();
        }
        else {
            this.smallSubPageDirectCaches = null;
            this.normalDirectCaches = null;
        }
        if (heapArena != null) {
            this.smallSubPageHeapCaches = createSubPageCaches(smallCacheSize, heapArena.sizeClass.nSubpages);
            this.normalHeapCaches = createNormalCaches(normalCacheSize, maxCachedBufferCapacity, heapArena);
            heapArena.numThreadCaches.getAndIncrement();
        }
        else {
            this.smallSubPageHeapCaches = null;
            this.normalHeapCaches = null;
        }
        if ((this.smallSubPageDirectCaches != null || this.normalDirectCaches != null || this.smallSubPageHeapCaches != null || this.normalHeapCaches != null) && freeSweepAllocationThreshold < 1) {
            throw new IllegalArgumentException("freeSweepAllocationThreshold: " + freeSweepAllocationThreshold + " (expected: > 0)");
        }
        this.freeOnFinalize = (useFinalizer ? new PoolThreadCache.FreeOnFinalize(this, (PoolThreadCache.PoolThreadCache$1)null) : null);
    }
    
    private static <T> PoolThreadCache.MemoryRegionCache<T>[] createSubPageCaches(final int cacheSize, final int numCaches) {
        if (cacheSize > 0 && numCaches > 0) {
            final PoolThreadCache.MemoryRegionCache<T>[] cache = (PoolThreadCache.MemoryRegionCache<T>[])new PoolThreadCache.MemoryRegionCache[numCaches];
            for (int i = 0; i < cache.length; ++i) {
                cache[i] = (PoolThreadCache.MemoryRegionCache<T>)new PoolThreadCache.SubPageMemoryRegionCache(cacheSize);
            }
            return cache;
        }
        return null;
    }
    
    private static <T> PoolThreadCache.MemoryRegionCache<T>[] createNormalCaches(final int cacheSize, final int maxCachedBufferCapacity, final PoolArena<T> area) {
        if (cacheSize > 0 && maxCachedBufferCapacity > 0) {
            final int max = Math.min(area.sizeClass.chunkSize, maxCachedBufferCapacity);
            final List<PoolThreadCache.MemoryRegionCache<T>> cache = new ArrayList<PoolThreadCache.MemoryRegionCache<T>>();
            for (int idx = area.sizeClass.nSubpages; idx < area.sizeClass.nSizes && area.sizeClass.sizeIdx2size(idx) <= max; ++idx) {
                cache.add((PoolThreadCache.MemoryRegionCache<T>)new PoolThreadCache.NormalMemoryRegionCache(cacheSize));
            }
            return cache.toArray(new PoolThreadCache.MemoryRegionCache[0]);
        }
        return null;
    }
    
    static int log2(final int val) {
        return 31 - Integer.numberOfLeadingZeros(val);
    }
    
    boolean allocateSmall(final PoolArena<?> area, final PooledByteBuf<?> buf, final int reqCapacity, final int sizeIdx) {
        return this.allocate(this.cacheForSmall(area, sizeIdx), buf, reqCapacity);
    }
    
    boolean allocateNormal(final PoolArena<?> area, final PooledByteBuf<?> buf, final int reqCapacity, final int sizeIdx) {
        return this.allocate(this.cacheForNormal(area, sizeIdx), buf, reqCapacity);
    }
    
    private boolean allocate(final PoolThreadCache.MemoryRegionCache<?> cache, final PooledByteBuf buf, final int reqCapacity) {
        if (cache == null) {
            return false;
        }
        final boolean allocated = cache.allocate(buf, reqCapacity, this);
        if (++this.allocations >= this.freeSweepAllocationThreshold) {
            this.allocations = 0;
            this.trim();
        }
        return allocated;
    }
    
    boolean add(final PoolArena<?> area, final PoolChunk chunk, final ByteBuffer nioBuffer, final long handle, final int normCapacity, final PoolArena.SizeClass sizeClass) {
        final int sizeIdx = area.sizeClass.size2SizeIdx(normCapacity);
        final PoolThreadCache.MemoryRegionCache<?> cache = this.cache(area, sizeIdx, sizeClass);
        return cache != null && !this.freed.get() && cache.add(chunk, nioBuffer, handle, normCapacity);
    }
    
    private PoolThreadCache.MemoryRegionCache<?> cache(final PoolArena<?> area, final int sizeIdx, final PoolArena.SizeClass sizeClass) {
        switch (PoolThreadCache.PoolThreadCache$1.$SwitchMap$io$netty$buffer$PoolArena$SizeClass[sizeClass.ordinal()]) {
            case 1: {
                return this.cacheForNormal(area, sizeIdx);
            }
            case 2: {
                return this.cacheForSmall(area, sizeIdx);
            }
            default: {
                throw new Error("Unexpected size class: " + sizeClass);
            }
        }
    }
    
    void free(final boolean finalizer) {
        if (this.freed.compareAndSet(false, true)) {
            if (this.freeOnFinalize != null) {
                PoolThreadCache.FreeOnFinalize.access$102(this.freeOnFinalize, (PoolThreadCache)null);
            }
            final int numFreed = free(this.smallSubPageDirectCaches, finalizer) + free(this.normalDirectCaches, finalizer) + free(this.smallSubPageHeapCaches, finalizer) + free(this.normalHeapCaches, finalizer);
            if (numFreed > 0 && PoolThreadCache.logger.isDebugEnabled()) {
                PoolThreadCache.logger.debug("Freed {} thread-local buffer(s) from thread: {}", (Object)numFreed, Thread.currentThread().getName());
            }
            if (this.directArena != null) {
                this.directArena.numThreadCaches.getAndDecrement();
            }
            if (this.heapArena != null) {
                this.heapArena.numThreadCaches.getAndDecrement();
            }
        }
    }
    
    private static int free(final PoolThreadCache.MemoryRegionCache<?>[] caches, final boolean finalizer) {
        if (caches == null) {
            return 0;
        }
        int numFreed = 0;
        for (final PoolThreadCache.MemoryRegionCache<?> c : caches) {
            numFreed += free(c, finalizer);
        }
        return numFreed;
    }
    
    private static int free(final PoolThreadCache.MemoryRegionCache<?> cache, final boolean finalizer) {
        if (cache == null) {
            return 0;
        }
        return cache.free(finalizer);
    }
    
    void trim() {
        trim(this.smallSubPageDirectCaches);
        trim(this.normalDirectCaches);
        trim(this.smallSubPageHeapCaches);
        trim(this.normalHeapCaches);
    }
    
    private static void trim(final PoolThreadCache.MemoryRegionCache<?>[] caches) {
        if (caches == null) {
            return;
        }
        for (final PoolThreadCache.MemoryRegionCache<?> c : caches) {
            trim(c);
        }
    }
    
    private static void trim(final PoolThreadCache.MemoryRegionCache<?> cache) {
        if (cache == null) {
            return;
        }
        cache.trim();
    }
    
    private PoolThreadCache.MemoryRegionCache<?> cacheForSmall(final PoolArena<?> area, final int sizeIdx) {
        if (area.isDirect()) {
            return cache((PoolThreadCache.MemoryRegionCache<?>[])this.smallSubPageDirectCaches, sizeIdx);
        }
        return cache((PoolThreadCache.MemoryRegionCache<?>[])this.smallSubPageHeapCaches, sizeIdx);
    }
    
    private PoolThreadCache.MemoryRegionCache<?> cacheForNormal(final PoolArena<?> area, final int sizeIdx) {
        final int idx = sizeIdx - area.sizeClass.nSubpages;
        if (area.isDirect()) {
            return cache((PoolThreadCache.MemoryRegionCache<?>[])this.normalDirectCaches, idx);
        }
        return cache((PoolThreadCache.MemoryRegionCache<?>[])this.normalHeapCaches, idx);
    }
    
    private static <T> PoolThreadCache.MemoryRegionCache<T> cache(final PoolThreadCache.MemoryRegionCache<T>[] cache, final int sizeIdx) {
        if (cache == null || sizeIdx >= cache.length) {
            return null;
        }
        return cache[sizeIdx];
    }
    
    static {
        logger = InternalLoggerFactory.getInstance(PoolThreadCache.class);
    }
}
