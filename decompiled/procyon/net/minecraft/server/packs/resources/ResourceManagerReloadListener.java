// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.Unit;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public interface ResourceManagerReloadListener extends PreparableReloadListener
{
    default CompletableFuture<Void> reload(final SharedState state, final Executor backgroundExecutor, final PreparationBarrier preparation, final Executor gameExecutor) {
        final ResourceManager resourceManager = state.resourceManager();
        return preparation.wait(Unit.INSTANCE).thenRunAsync(() -> {
            final ProfilerFiller profilerFiller = Profiler.get();
            profilerFiller.push("listener");
            this.onResourceManagerReload(resourceManager);
            profilerFiller.pop();
        }, gameExecutor);
    }
    
    void onResourceManagerReload(final ResourceManager p0);
}
