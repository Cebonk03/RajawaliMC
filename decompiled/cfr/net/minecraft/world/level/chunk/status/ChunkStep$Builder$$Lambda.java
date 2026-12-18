/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk.status;

import java.util.concurrent.CompletableFuture;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatusTask;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;

final class ChunkStep$Builder$$Lambda
implements ChunkStatusTask {
    private static transient /* synthetic */ String wCJVhRFica = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ChunkStep$Builder$$Lambda() {
    }

    public CompletableFuture doWork(WorldGenContext worldGenContext, ChunkStep chunkStep, StaticCache2D staticCache2D, ChunkAccess chunkAccess) {
        return ChunkStatusTasks.passThrough(worldGenContext, chunkStep, staticCache2D, chunkAccess);
    }
}

