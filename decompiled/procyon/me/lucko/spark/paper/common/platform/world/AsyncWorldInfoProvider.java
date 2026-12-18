// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.platform.world;

import java.util.Collection;
import java.util.concurrent.TimeoutException;
import java.util.logging.Level;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import me.lucko.spark.paper.common.SparkPlugin;
import java.util.function.Supplier;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import me.lucko.spark.paper.common.SparkPlatform;

public class AsyncWorldInfoProvider
{
    private static final int TIMEOUT_SECONDS = 5;
    private final SparkPlatform platform;
    private final WorldInfoProvider provider;
    
    public AsyncWorldInfoProvider(final SparkPlatform platform, final WorldInfoProvider provider) {
        this.platform = platform;
        this.provider = ((provider == WorldInfoProvider.NO_OP) ? null : provider);
    }
    
    private <T> CompletableFuture<T> async(final Function<WorldInfoProvider, T> function) {
        if (this.provider == null) {
            return null;
        }
        if (this.provider.mustCallSync()) {
            final SparkPlugin plugin = this.platform.getPlugin();
            final Supplier<Object> supplier = () -> function.apply(this.provider);
            final SparkPlugin obj = plugin;
            Objects.requireNonNull(obj);
            return CompletableFuture.supplyAsync((Supplier<T>)supplier, obj::executeSync);
        }
        return CompletableFuture.completedFuture(function.apply(this.provider));
    }
    
    private <T> T get(final CompletableFuture<T> future) {
        if (future == null) {
            return null;
        }
        try {
            return future.get(5L, TimeUnit.SECONDS);
        }
        catch (final InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
        catch (final TimeoutException e2) {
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
        return (CompletableFuture<Collection<WorldInfoProvider.DataPackInfo>>)this.async(WorldInfoProvider::pollDataPacks);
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
