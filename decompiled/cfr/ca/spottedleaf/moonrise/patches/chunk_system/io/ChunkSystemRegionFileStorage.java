/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.io;

import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import java.io.IOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.storage.RegionFile;

public interface ChunkSystemRegionFileStorage {
    public boolean moonrise$doesRegionFileNotExistNoIO(int var1, int var2);

    public RegionFile moonrise$getRegionFileIfLoaded(int var1, int var2);

    public RegionFile moonrise$getRegionFileIfExists(int var1, int var2) throws IOException;

    public MoonriseRegionFileIO.RegionDataController.WriteData moonrise$startWrite(int var1, int var2, CompoundTag var3) throws IOException;

    public void moonrise$finishWrite(int var1, int var2, MoonriseRegionFileIO.RegionDataController.WriteData var3) throws IOException;

    public MoonriseRegionFileIO.RegionDataController.ReadData moonrise$readData(int var1, int var2) throws IOException;

    public CompoundTag moonrise$finishRead(int var1, int var2, MoonriseRegionFileIO.RegionDataController.ReadData var3) throws IOException;
}

