/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.platform.world;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;
import java.util.logging.Level;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.SparkPlugin;
import me.lucko.spark.paper.common.platform.world.ChunkInfo;
import me.lucko.spark.paper.common.platform.world.WorldInfoProvider;

public class AsyncWorldInfoProvider {
    private static final int TIMEOUT_SECONDS = 5;
    private final SparkPlatform platform;
    private final WorldInfoProvider provider;
    private static transient /* synthetic */ String IuVYkvOiCp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public AsyncWorldInfoProvider(SparkPlatform platform, WorldInfoProvider provider) {
        this.platform = platform;
        this.provider = provider == WorldInfoProvider.NO_OP ? null : provider;
    }

    private <T> CompletableFuture<T> async(Function<WorldInfoProvider, T> function) {
        if (this.provider == null) {
            return null;
        }
        if (this.provider.mustCallSync()) {
            SparkPlugin plugin = this.platform.getPlugin();
            return CompletableFuture.supplyAsync(() -> function.apply(this.provider), plugin::executeSync);
        }
        return CompletableFuture.completedFuture(function.apply(this.provider));
    }

    private <T> T get(CompletableFuture<T> future) {
        if (future == null) {
            return null;
        }
        try {
            return future.get(5L, TimeUnit.SECONDS);
        }
        catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
        catch (TimeoutException e) {
            this.platform.getPlugin().log(Level.WARNING, "Timed out waiting for world statistics");
            return null;
        }
    }

    public CompletableFuture<WorldInfoProvider.CountsResult> pollCounts() {
        return this.async(WorldInfoProvider::pollCounts);
    }

    public CompletableFuture<WorldInfoProvider.ChunksResult<? extends ChunkInfo<?>>> pollChunks() {
        return this.async(WorldInfoProvider::pollChunks);
    }

    public CompletableFuture<WorldInfoProvider.GameRulesResult> pollGameRules() {
        return this.async(WorldInfoProvider::pollGameRules);
    }

    public CompletableFuture<Collection<WorldInfoProvider.DataPackInfo>> pollDataPacks() {
        return this.async(WorldInfoProvider::pollDataPacks);
    }

    public WorldInfoProvider.CountsResult getCounts() {
        return this.get(this.pollCounts());
    }

    public WorldInfoProvider.ChunksResult<? extends ChunkInfo<?>> getChunks() {
        return this.get(this.pollChunks());
    }

    public WorldInfoProvider.GameRulesResult getGameRules() {
        return this.get(this.pollGameRules());
    }

    public Collection<WorldInfoProvider.DataPackInfo> getDataPacks() {
        return this.get(this.pollDataPacks());
    }
}

