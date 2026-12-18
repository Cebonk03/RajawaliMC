/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.storage;

import java.io.IOException;
import net.minecraft.world.level.chunk.storage.RegionFile;

public interface ChunkSystemChunkBuffer {
    public boolean moonrise$getWriteOnClose();

    public void moonrise$setWriteOnClose(boolean var1);

    public void moonrise$write(RegionFile var1) throws IOException;
}

