/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.chunk_system.storage;

import ca.spottedleaf.moonrise.patches.chunk_system.io.MoonriseRegionFileIO;
import java.io.IOException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;

public interface ChunkSystemRegionFile {
    public MoonriseRegionFileIO.RegionDataController.WriteData moonrise$startWrite(CompoundTag var1, ChunkPos var2) throws IOException;
}

