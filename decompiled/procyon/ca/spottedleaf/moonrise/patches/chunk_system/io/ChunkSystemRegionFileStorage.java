// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.io;

import net.minecraft.nbt.CompoundTag;
import java.io.IOException;
import net.minecraft.world.level.chunk.storage.RegionFile;

public interface ChunkSystemRegionFileStorage
{
    boolean moonrise$doesRegionFileNotExistNoIO(final int p0, final int p1);
    
    RegionFile moonrise$getRegionFileIfLoaded(final int p0, final int p1);
    
    RegionFile moonrise$getRegionFileIfExists(final int p0, final int p1) throws IOException;
    
    MoonriseRegionFileIO.RegionDataController.WriteData moonrise$startWrite(final int p0, final int p1, final CompoundTag p2) throws IOException;
    
    void moonrise$finishWrite(final int p0, final int p1, final MoonriseRegionFileIO.RegionDataController.WriteData p2) throws IOException;
    
    MoonriseRegionFileIO.RegionDataController.ReadData moonrise$readData(final int p0, final int p1) throws IOException;
    
    CompoundTag moonrise$finishRead(final int p0, final int p1, final MoonriseRegionFileIO.RegionDataController.ReadData p2) throws IOException;
}
