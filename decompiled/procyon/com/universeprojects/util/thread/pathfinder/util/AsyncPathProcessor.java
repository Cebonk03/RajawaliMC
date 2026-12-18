// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.pathfinder.util;

import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.pathfinder.Path;
import java.util.concurrent.Executor;
import com.universeprojects.util.thread.Threads;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.NotNull;

public class AsyncPathProcessor
{
    protected static CompletableFuture<Void> queue(@NotNull final AsyncPath path) {
        Objects.requireNonNull(path);
        return CompletableFuture.runAsync(path::process, Threads.PATH_PROCESS_EXECUTOR);
    }
    
    public static void awaitProcessing(@Nullable final Path path, final Consumer<Path> afterProcessing) {
        if (path != null && !path.isProcessed() && path instanceof AsyncPath) {
            final AsyncPath asyncPath = (AsyncPath)path;
            asyncPath.schedulePostProcessing(() -> afterProcessing.accept(path));
        }
        else {
            afterProcessing.accept(path);
        }
    }
}
