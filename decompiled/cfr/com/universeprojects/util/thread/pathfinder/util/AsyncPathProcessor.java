/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.pathfinder.util;

import com.universeprojects.util.thread.Threads;
import com.universeprojects.util.thread.pathfinder.util.AsyncPath;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.world.level.pathfinder.Path;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AsyncPathProcessor {
    private static transient /* synthetic */ String XNPSfxeCBn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected static CompletableFuture<Void> queue(@NotNull AsyncPath path) {
        return CompletableFuture.runAsync(path::process, Threads.PATH_PROCESS_EXECUTOR);
    }

    public static void awaitProcessing(@Nullable Path path, Consumer<@Nullable Path> afterProcessing) {
        if (path != null && !path.isProcessed() && path instanceof AsyncPath) {
            AsyncPath asyncPath = (AsyncPath)path;
            asyncPath.schedulePostProcessing(() -> afterProcessing.accept(path));
        } else {
            afterProcessing.accept(path);
        }
    }
}

