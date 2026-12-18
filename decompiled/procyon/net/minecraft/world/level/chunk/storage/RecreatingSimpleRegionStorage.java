// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import java.io.IOException;
import org.apache.commons.io.FileUtils;
import java.util.concurrent.CompletableFuture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import java.util.function.Supplier;
import net.minecraft.util.datafix.DataFixTypes;
import com.mojang.datafixers.DataFixer;
import java.nio.file.Path;

public class RecreatingSimpleRegionStorage extends SimpleRegionStorage
{
    private final IOWorker writeWorker;
    private final Path writeFolder;
    
    public RecreatingSimpleRegionStorage(final RegionStorageInfo info, final Path folder, final RegionStorageInfo writeInfo, final Path writeFolder, final DataFixer fixerUpper, final boolean sync, final DataFixTypes dataFixType, final Supplier<LegacyTagFixer> legacyFixer) {
        super(info, folder, fixerUpper, sync, dataFixType, legacyFixer);
        this.writeFolder = writeFolder;
        this.writeWorker = new IOWorker(writeInfo, writeFolder, sync);
    }
    
    @Override
    public CompletableFuture<Void> write(final ChunkPos chunkPos, final Supplier<CompoundTag> data) {
        this.markChunkDone(chunkPos);
        return this.writeWorker.store(chunkPos, data);
    }
    
    @Override
    public void close() throws IOException {
        super.close();
        this.writeWorker.close();
        if (this.writeFolder.toFile().exists()) {
            FileUtils.deleteDirectory(this.writeFolder.toFile());
        }
    }
}
