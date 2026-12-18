// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import com.mojang.datafixers.util.Function5;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.UUIDUtil;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import java.net.URL;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Set;
import java.net.Proxy;
import com.google.common.hash.HashFunction;
import com.mojang.logging.LogUtils;
import java.util.function.Supplier;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.nio.file.Files;
import com.mojang.datafixers.util.Either;
import java.util.function.Function;
import com.google.common.hash.HashCode;
import java.util.Optional;
import java.time.Instant;
import net.minecraft.util.HttpUtil;
import java.util.UUID;
import java.util.Map;
import java.io.IOException;
import net.minecraft.util.FileUtil;
import java.util.concurrent.Executor;
import net.minecraft.util.Util;
import net.minecraft.util.thread.ConsecutiveExecutor;
import net.minecraft.util.eventlog.JsonEventLog;
import java.nio.file.Path;
import org.slf4j.Logger;

public class DownloadQueue implements AutoCloseable
{
    private static final Logger LOGGER;
    private static final int MAX_KEPT_PACKS = 20;
    private final Path cacheDir;
    private final JsonEventLog<LogEntry> eventLog;
    private final ConsecutiveExecutor tasks;
    
    public DownloadQueue(final Path cacheDir) throws IOException {
        this.tasks = new ConsecutiveExecutor(Util.nonCriticalIoPool(), "download-queue");
        FileUtil.createDirectoriesSafe(this.cacheDir = cacheDir);
        this.eventLog = JsonEventLog.open(LogEntry.CODEC, cacheDir.resolve("log.json"));
        DownloadCacheCleaner.vacuumCacheDir(cacheDir, 20);
    }
    
    private BatchResult runDownload(final BatchConfig batchConfig, final Map<UUID, DownloadRequest> downloads) {
        final BatchResult batchResult = new BatchResult();
        downloads.forEach((uuid, request) -> {
            final Path path = this.cacheDir.resolve(uuid.toString());
            Path path2 = null;
            try {
                path2 = HttpUtil.downloadFile(path, request.url, batchConfig.headers, batchConfig.hashFunction, request.hash, batchConfig.maxSize, batchConfig.proxy, batchConfig.listener);
                batchResult.downloaded.put(uuid, path2);
            }
            catch (final Exception var9) {
                DownloadQueue.LOGGER.error("Failed to download {}", request.url, var9);
                batchResult.failed.add(uuid);
            }
            try {
                final JsonEventLog<LogEntry> eventLog = this.eventLog;
                new LogEntry(uuid, request.url.toString(), Instant.now(), Optional.ofNullable(request.hash).map((Function<? super HashCode, ? extends String>)HashCode::toString), (path2 != null) ? this.getFileInfo(path2) : Either.left("download_failed"));
                final LogEntry data;
                eventLog.write(data);
            }
            catch (final Exception var10) {
                DownloadQueue.LOGGER.error("Failed to log download of {}", request.url, var10);
            }
            return;
        });
        return batchResult;
    }
    
    private Either<String, FileInfoEntry> getFileInfo(final Path path) {
        try {
            final long size = Files.size(path);
            final Path path2 = this.cacheDir.relativize(path);
            return Either.right(new FileInfoEntry(path2.toString(), size));
        }
        catch (final IOException var5) {
            DownloadQueue.LOGGER.error("Failed to get file size of {}", path, var5);
            return Either.left("no_access");
        }
    }
    
    public CompletableFuture<BatchResult> downloadBatch(final BatchConfig batchConfig, final Map<UUID, DownloadRequest> downloads) {
        final Supplier<BatchResult> supplier = () -> this.runDownload(batchConfig, downloads);
        final ConsecutiveExecutor tasks = this.tasks;
        Objects.requireNonNull(tasks);
        return CompletableFuture.supplyAsync(supplier, tasks::schedule);
    }
    
    @Override
    public void close() throws IOException {
        this.tasks.close();
        this.eventLog.close();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    record BatchConfig(HashFunction hashFunction, int maxSize, Map<String, String> headers, Proxy proxy, HttpUtil.DownloadProgressListener listener) {}
    
    record BatchResult(Map<UUID, Path> downloaded, Set<UUID> failed) {
        public BatchResult {
            this(new HashMap<UUID, Path>(), new HashSet<UUID>());
        }
    }
    
    record DownloadRequest(URL url, HashCode hash) {}
    
    record FileInfoEntry(String name, long size) {
        public static final Codec<FileInfoEntry> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.STRING.fieldOf("name").forGetter(FileInfoEntry::name), Codec.LONG.fieldOf("size").forGetter(FileInfoEntry::size)).apply(instance, FileInfoEntry::new));
        }
    }
    
    record LogEntry(UUID id, String url, Instant time, Optional<String> hash, Either<String, FileInfoEntry> errorOrFileInfo) {
        public static final Codec<LogEntry> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(UUIDUtil.STRING_CODEC.fieldOf("id").forGetter(LogEntry::id), Codec.STRING.fieldOf("url").forGetter(LogEntry::url), ExtraCodecs.INSTANT_ISO8601.fieldOf("time").forGetter(LogEntry::time), Codec.STRING.optionalFieldOf("hash").forGetter(LogEntry::hash), Codec.mapEither(Codec.STRING.fieldOf("error"), FileInfoEntry.CODEC.fieldOf("file")).forGetter(LogEntry::errorOrFileInfo)).apply(instance, LogEntry::new));
        }
    }
}
