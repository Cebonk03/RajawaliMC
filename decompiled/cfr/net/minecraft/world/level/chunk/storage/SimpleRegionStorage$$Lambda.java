/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk.storage;

import java.util.concurrent.CompletableFuture;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.ChunkScanAccess;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;

final class SimpleRegionStorage$$Lambda
implements ChunkScanAccess {
    private final SimpleRegionStorage arg$1;
    private static transient /* synthetic */ String DQmXVyjZHS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SimpleRegionStorage$$Lambda(SimpleRegionStorage simpleRegionStorage) {
        this.arg$1 = simpleRegionStorage;
    }

    public CompletableFuture scanChunk(ChunkPos chunkPos, StreamTagVisitor streamTagVisitor) {
        return this.arg$1.lambda$chunkScanner$3(chunkPos, streamTagVisitor);
    }
}

