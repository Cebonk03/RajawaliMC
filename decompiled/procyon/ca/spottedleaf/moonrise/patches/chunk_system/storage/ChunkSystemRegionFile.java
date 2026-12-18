// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.storage;

import java.io.IOException;
import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.nbt.CompoundTag;

public interface ChunkSystemRegionFile
{
    MoonriseRegionFileIO.RegionDataController.WriteData moonrise$startWrite(final CompoundTag p0, final ChunkPos p1) throws IOException;
}
