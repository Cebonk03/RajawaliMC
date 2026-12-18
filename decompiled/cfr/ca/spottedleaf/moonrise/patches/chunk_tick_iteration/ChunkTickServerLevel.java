/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_tick_iteration;

import ca.spottedleaf.moonrise.common.list.ReferenceList;
import net.minecraft.world.level.chunk.LevelChunk;

public interface ChunkTickServerLevel {
    public ReferenceList<LevelChunk> moonrise$getPlayerTickingChunks();

    public void moonrise$markChunkForPlayerTicking(LevelChunk var1);

    public void moonrise$removeChunkForPlayerTicking(LevelChunk var1);

    public void moonrise$addPlayerTickingRequest(int var1, int var2);

    public void moonrise$removePlayerTickingRequest(int var1, int var2);
}

