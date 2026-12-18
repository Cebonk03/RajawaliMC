// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level.storage;

import java.io.IOException;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;

public interface ChunkSystemSectionStorage
{
    RegionFileStorage moonrise$getRegionStorage();
    
    void moonrise$close() throws IOException;
}
