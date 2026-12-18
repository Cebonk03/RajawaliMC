/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.level.storage;

import java.io.IOException;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;

public interface ChunkSystemSectionStorage {
    public RegionFileStorage moonrise$getRegionStorage();

    public void moonrise$close() throws IOException;
}

