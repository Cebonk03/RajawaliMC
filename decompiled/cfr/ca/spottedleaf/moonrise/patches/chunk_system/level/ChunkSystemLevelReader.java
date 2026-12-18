/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.level;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkSystemLevelReader {
    public ChunkAccess moonrise$syncLoadNonFull(int var1, int var2, ChunkStatus var3);
}

