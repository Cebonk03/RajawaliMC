/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs;

import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.net.Proxy;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.packs.DownloadCacheCleaner;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.FileUtil;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.Util;
import net.minecraft.util.eventlog.JsonEventLog;
import net.minecraft.util.thread.ConsecutiveExecutor;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class DownloadQueue
implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_KEPT_PACKS = 20;
    private final Path cacheDir;
    private final JsonEventLog<LogEntry> eventLog;
    private final ConsecutiveExecutor tasks = new ConsecutiveExecutor(Util.nonCriticalIoPool(), "download-queue");
    private static transient /* synthetic */ String HEVSepvFje = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DownloadQueue(Path cacheDir) throws IOException {
        this.cacheDir = cacheDir;
        FileUtil.createDirectoriesSafe(cacheDir);
        this.eventLog = JsonEventLog.open(LogEntry.CODEC, cacheDir.resolve("log.json"));
        DownloadCacheCleaner.vacuumCacheDir(cacheDir, 20);
    }

    private BatchResult runDownload(BatchConfig batchConfig, Map<UUID, DownloadRequest> downloads) {
        BatchResult batchResult = new BatchResult();
        downloads.forEach((uuid, request) -> {
            Path path = this.cacheDir.resolve(uuid.toString());
            Path path1 = null;
            try {
                path1 = HttpUtil.downloadFile(path, request.url, batchConfig.headers, batchConfig.hashFunction, request.hash, batchConfig.maxSize, batchConfig.proxy, batchConfig.listener);
                batchResult.downloaded.put((UUID)uuid, path1);
            }
            catch (Exception var9) {
                LOGGER.error("Failed to download {}", (Object)request.url, (Object)var9);
                batchResult.failed.add((UUID)uuid);
            }
            try {
                this.eventLog.write(new LogEntry((UUID)uuid, request.url.toString(), Instant.now(), Optional.ofNullable(request.hash).map(HashCode::toString), path1 != null ? this.getFileInfo(path1) : Either.left("download_failed")));
            }
            catch (Exception var8) {
                LOGGER.error("Failed to log download of {}", (Object)request.url, (Object)var8);
            }
        });
        return batchResult;
    }

    private Either<String, FileInfoEntry> getFileInfo(Path path) {
        try {
            long size = Files.size(path);
            Path path1 = this.cacheDir.relativize(path);
            return Either.right(new FileInfoEntry(path1.toString(), size));
        }
        catch (IOException var5) {
            LOGGER.error("Failed to get file size of {}", (Object)path, (Object)var5);
            return Either.left("no_access");
        }
    }

    public CompletableFuture<BatchResult> downloadBatch(BatchConfig batchConfig, Map<UUID, DownloadRequest> downloads) {
        return CompletableFuture.supplyAsync(() -> this.runDownload(batchConfig, downloads), this.tasks::schedule);
    }

    @Override
    public void close() throws IOException {
        this.tasks.close();
        this.eventLog.close();
    }

    record LogEntry(UUID id, String url, Instant time, Optional<String> hash, Either<String, FileInfoEntry> errorOrFileInfo) {
        public static final Codec<LogEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)UUIDUtil.STRING_CODEC.fieldOf("id")).forGetter(LogEntry::id), ((MapCodec)Codec.STRING.fieldOf("url")).forGetter(LogEntry::url), ((MapCodec)ExtraCodecs.INSTANT_ISO8601.fieldOf("time")).forGetter(LogEntry::time), Codec.STRING.optionalFieldOf("hash").forGetter(LogEntry::hash), Codec.mapEither(Codec.STRING.fieldOf("error"), FileInfoEntry.CODEC.fieldOf("file")).forGetter(LogEntry::errorOrFileInfo)).apply((Applicative<LogEntry, ?>)instance, LogEntry::new));
        private static transient /* synthetic */ String mvFPXVlMnJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record BatchResult(Map<UUID, Path> downloaded, Set<UUID> failed) {
        private static transient /* synthetic */ String VYobEAAUHg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public BatchResult() {
            this(new HashMap<UUID, Path>(), new HashSet<UUID>());
        }
    }

    public record BatchConfig(HashFunction hashFunction, int maxSize, Map<String, String> headers, Proxy proxy, HttpUtil.DownloadProgressListener listener) {
        private static transient /* synthetic */ String GqrysrqNBv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    record FileInfoEntry(String name, long size) {
        public static final Codec<FileInfoEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)Codec.STRING.fieldOf("name")).forGetter(FileInfoEntry::name), ((MapCodec)Codec.LONG.fieldOf("size")).forGetter(FileInfoEntry::size)).apply((Applicative<FileInfoEntry, ?>)instance, FileInfoEntry::new));
        private static transient /* synthetic */ String DdkYJLofXk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record DownloadRequest(URL url, @Nullable HashCode hash) {
        private static transient /* synthetic */ String HgIszngbzS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

