package ca.spottedleaf.moonrise.patches.chunk_system.io;

import java.io.IOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.storage.RegionFile;

public interface ChunkSystemRegionFileStorage {
   boolean moonrise$doesRegionFileNotExistNoIO(int var1, int var2);

   RegionFile moonrise$getRegionFileIfLoaded(int var1, int var2);

   RegionFile moonrise$getRegionFileIfExists(int var1, int var2) throws IOException;

   MoonriseRegionFileIO.RegionDataController.WriteData moonrise$startWrite(int var1, int var2, CompoundTag var3) throws IOException;

   void moonrise$finishWrite(int var1, int var2, MoonriseRegionFileIO.RegionDataController.WriteData var3) throws IOException;

   MoonriseRegionFileIO.RegionDataController.ReadData moonrise$readData(int var1, int var2) throws IOException;

   CompoundTag moonrise$finishRead(int var1, int var2, MoonriseRegionFileIO.RegionDataController.ReadData var3) throws IOException;
}
