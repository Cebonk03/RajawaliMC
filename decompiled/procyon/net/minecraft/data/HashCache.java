// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import com.google.common.collect.UnmodifiableIterator;
import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.nio.file.OpenOption;
import java.nio.file.LinkOption;
import java.util.Objects;
import com.google.common.hash.HashCode;
import java.util.concurrent.atomic.AtomicInteger;
import com.mojang.logging.LogUtils;
import java.nio.file.FileVisitor;
import java.nio.file.FileVisitResult;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.SimpleFileVisitor;
import org.apache.commons.lang3.mutable.MutableInt;
import java.time.temporal.TemporalAccessor;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;
import com.google.common.collect.ImmutableMap;
import java.io.IOException;
import java.util.Iterator;
import java.util.HashMap;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.util.HashSet;
import net.minecraft.WorldVersion;
import java.util.Collection;
import java.nio.charset.StandardCharsets;
import com.google.common.hash.Hashing;
import java.util.Set;
import java.util.Map;
import java.nio.file.Path;
import org.slf4j.Logger;

public class HashCache
{
    static final Logger LOGGER;
    private static final String HEADER_MARKER = "// ";
    private final Path rootDir;
    private final Path cacheDir;
    private final String versionId;
    private final Map<String, ProviderCache> caches;
    private final Set<String> cachesToWrite;
    final Set<Path> cachePaths;
    private final int initialCount;
    private int writes;
    
    private Path getProviderCachePath(final String provider) {
        return this.cacheDir.resolve(Hashing.sha1().hashString(provider, StandardCharsets.UTF_8).toString());
    }
    
    public HashCache(final Path rootDir, final Collection<String> providers, final WorldVersion version) throws IOException {
        this.cachesToWrite = new HashSet<String>();
        this.cachePaths = new HashSet<Path>();
        this.versionId = version.id();
        this.rootDir = rootDir;
        Files.createDirectories(this.cacheDir = rootDir.resolve(".cache"), (FileAttribute<?>[])new FileAttribute[0]);
        final Map<String, ProviderCache> map = new HashMap<String, ProviderCache>();
        int i = 0;
        for (final String string : providers) {
            final Path providerCachePath = this.getProviderCachePath(string);
            this.cachePaths.add(providerCachePath);
            final ProviderCache cache = readCache(rootDir, providerCachePath);
            map.put(string, cache);
            i += cache.count();
        }
        this.caches = map;
        this.initialCount = i;
    }
    
    private static ProviderCache readCache(final Path rootDir, final Path cachePath) {
        if (Files.isReadable(cachePath)) {
            try {
                return ProviderCache.load(rootDir, cachePath);
            }
            catch (final Exception var3) {
                HashCache.LOGGER.warn("Failed to parse cache {}, discarding", cachePath, var3);
            }
        }
        return new ProviderCache("unknown", ImmutableMap.of());
    }
    
    public boolean shouldRunInThisVersion(final String provider) {
        final ProviderCache providerCache = this.caches.get(provider);
        return providerCache == null || !providerCache.version.equals(this.versionId);
    }
    
    public CompletableFuture<UpdateResult> generateUpdate(final String provider, final UpdateFunction updateFunction) {
        final ProviderCache providerCache = this.caches.get(provider);
        if (providerCache == null) {
            throw new IllegalStateException("Provider not registered: " + provider);
        }
        final CacheUpdater cacheUpdater = new CacheUpdater(provider, this.versionId, providerCache);
        return updateFunction.update(cacheUpdater).thenApply(object -> cacheUpdater.close());
    }
    
    public void applyUpdate(final UpdateResult updateResult) {
        this.caches.put(updateResult.providerId(), updateResult.cache());
        this.cachesToWrite.add(updateResult.providerId());
        this.writes += updateResult.writes();
    }
    
    public void purgeStaleAndWrite() throws IOException {
        final Set<Path> set = new HashSet<Path>();
        this.caches.forEach((cacheName, providerCache) -> {
            if (this.cachesToWrite.contains(cacheName)) {
                final Path providerCachePath = this.getProviderCachePath(cacheName);
                providerCache.save(this.rootDir, providerCachePath, DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(ZonedDateTime.now()) + "\t" + cacheName);
            }
            set.addAll(providerCache.data().keySet());
            return;
        });
        set.add(this.rootDir.resolve("version.json"));
        final MutableInt mutableInt = new MutableInt();
        final MutableInt mutableInt2 = new MutableInt();
        Files.walkFileTree(this.rootDir, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(final Path path, final BasicFileAttributes basicFileAttributes) {
                if (HashCache.this.cachePaths.contains(path)) {
                    return FileVisitResult.CONTINUE;
                }
                mutableInt.increment();
                if (set.contains(path)) {
                    return FileVisitResult.CONTINUE;
                }
                try {
                    Files.delete(path);
                }
                catch (final IOException var4) {
                    HashCache.LOGGER.warn("Failed to delete file {}", path, var4);
                }
                mutableInt2.increment();
                return FileVisitResult.CONTINUE;
            }
        });
        HashCache.LOGGER.info("Caching: total files: {}, old count: {}, new count: {}, removed stale: {}, written: {}", mutableInt, this.initialCount, set.size(), mutableInt2, this.writes);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    static class CacheUpdater implements CachedOutput
    {
        private final String provider;
        private final ProviderCache oldCache;
        private final ProviderCacheBuilder newCache;
        private final AtomicInteger writes;
        private volatile boolean closed;
        
        CacheUpdater(final String provider, final String version, final ProviderCache oldCache) {
            this.writes = new AtomicInteger();
            this.provider = provider;
            this.oldCache = oldCache;
            this.newCache = new ProviderCacheBuilder(version);
        }
        
        private boolean shouldWrite(final Path key, final HashCode value) {
            return !Objects.equals(this.oldCache.get(key), value) || !Files.exists(key, new LinkOption[0]);
        }
        
        @Override
        public void writeIfNeeded(final Path filePath, final byte[] data, final HashCode hashCode) throws IOException {
            if (this.closed) {
                throw new IllegalStateException("Cannot write to cache as it has already been closed");
            }
            if (this.shouldWrite(filePath, hashCode)) {
                this.writes.incrementAndGet();
                Files.createDirectories(filePath.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
                Files.write(filePath, data, new OpenOption[0]);
            }
            this.newCache.put(filePath, hashCode);
        }
        
        public UpdateResult close() {
            this.closed = true;
            return new UpdateResult(this.provider, this.newCache.build(), this.writes.get());
        }
    }
    
    record ProviderCache(String version, ImmutableMap<Path, HashCode> data) {
        public HashCode get(final Path path) {
            return this.data.get(path);
        }
        
        public int count() {
            return this.data.size();
        }
        
        public static ProviderCache load(final Path rootDir, final Path cachePath) throws IOException {
            ProviderCache var7;
            try (final BufferedReader bufferedReader = Files.newBufferedReader(cachePath, StandardCharsets.UTF_8)) {
                final String line = bufferedReader.readLine();
                if (!line.startsWith("// ")) {
                    throw new IllegalStateException("Missing cache file header");
                }
                final String[] parts = line.substring("// ".length()).split("\t", 2);
                final String string = parts[0];
                final ImmutableMap.Builder<Path, HashCode> builder = ImmutableMap.builder();
                bufferedReader.lines().forEach(line1 -> {
                    final int index = line1.indexOf(32);
                    builder.put(rootDir.resolve(line1.substring(index + 1)), HashCode.fromString(line1.substring(0, index)));
                    return;
                });
                var7 = new ProviderCache(string, builder.build());
            }
            return var7;
        }
        
        public void save(final Path rootDir, final Path cachePath, final String date) {
            try (final BufferedWriter bufferedWriter = Files.newBufferedWriter(cachePath, StandardCharsets.UTF_8, new OpenOption[0])) {
                bufferedWriter.write("// ");
                bufferedWriter.write(this.version);
                bufferedWriter.write(9);
                bufferedWriter.write(date);
                bufferedWriter.newLine();
                for (final Map.Entry<Path, HashCode> entry : this.data.entrySet()) {
                    bufferedWriter.write(entry.getValue().toString());
                    bufferedWriter.write(32);
                    bufferedWriter.write(rootDir.relativize(entry.getKey()).toString());
                    bufferedWriter.newLine();
                }
            }
            catch (final IOException var9) {
                HashCache.LOGGER.warn("Unable write cachefile {}: {}", cachePath, var9);
            }
        }
    }
    
    record ProviderCacheBuilder(String version, ConcurrentMap<Path, HashCode> data) {
        ProviderCacheBuilder(final String version) {
            this(version, new ConcurrentHashMap<Path, HashCode>());
        }
        
        public void put(final Path key, final HashCode value) {
            this.data.put(key, value);
        }
        
        public ProviderCache build() {
            return new ProviderCache(this.version, ImmutableMap.copyOf((Map<? extends Path, ? extends HashCode>)this.data));
        }
    }
    
    record UpdateResult(String providerId, ProviderCache cache, int writes) {}
    
    @FunctionalInterface
    public interface UpdateFunction
    {
        CompletableFuture<?> update(final CachedOutput p0);
    }
}
