/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.level.chunk;

import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkSystemChunkStatus {
    public boolean moonrise$isParallelCapable();

    public void moonrise$setParallelCapable(boolean var1);

    public int moonrise$getWriteRadius();

    public void moonrise$setWriteRadius(int var1);

    public ChunkStatus moonrise$getNextStatus();

    public boolean moonrise$isEmptyLoadStatus();

    public void moonrise$setEmptyLoadStatus(boolean var1);

    public boolean moonrise$isEmptyGenStatus();

    public AtomicBoolean moonrise$getWarnedAboutNoImmediateComplete();
}

