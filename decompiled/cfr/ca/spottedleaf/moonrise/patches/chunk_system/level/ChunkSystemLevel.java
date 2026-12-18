/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.level;

import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import ca.spottedleaf.moonrise.patches.chunk_system.level.entity.EntityLookup;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkSystemLevel {
    public EntityLookup moonrise$getEntityLookup();

    public void moonrise$setEntityLookup(EntityLookup var1);

    public LevelChunk moonrise$getFullChunkIfLoaded(int var1, int var2);

    public ChunkAccess moonrise$getAnyChunkIfLoaded(int var1, int var2);

    public ChunkAccess moonrise$getSpecificChunkIfLoaded(int var1, int var2, ChunkStatus var3);

    public void moonrise$midTickTasks();

    public ChunkData moonrise$getChunkData(long var1);

    public ChunkData moonrise$getChunkData(int var1, int var2);

    public ChunkData moonrise$requestChunkData(long var1);

    public ChunkData moonrise$releaseChunkData(long var1);

    public boolean moonrise$areChunksLoaded(int var1, int var2, int var3, int var4);
}

