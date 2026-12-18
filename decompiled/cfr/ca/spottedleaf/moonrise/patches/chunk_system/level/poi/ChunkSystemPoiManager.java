/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.level.poi;

import ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk;
import ca.spottedleaf.moonrise.patches.chunk_system.level.storage.ChunkSystemSectionStorage;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;

public interface ChunkSystemPoiManager
extends ChunkSystemSectionStorage {
    public ServerLevel moonrise$getWorld();

    public void moonrise$onUnload(long var1);

    public void moonrise$loadInPoiChunk(PoiChunk var1);

    public void moonrise$checkConsistency(ChunkAccess var1);
}

