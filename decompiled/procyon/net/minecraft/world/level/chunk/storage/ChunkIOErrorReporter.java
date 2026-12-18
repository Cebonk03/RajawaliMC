// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk.storage;

import net.minecraft.CrashReportCategory;
import java.util.Objects;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.world.level.ChunkPos;

public interface ChunkIOErrorReporter
{
    void reportChunkLoadFailure(final Throwable p0, final RegionStorageInfo p1, final ChunkPos p2);
    
    void reportChunkSaveFailure(final Throwable p0, final RegionStorageInfo p1, final ChunkPos p2);
    
    default ReportedException createMisplacedChunkReport(final ChunkPos pos, final ChunkPos expectedPos) {
        final CrashReport crashReport = CrashReport.forThrowable(new IllegalStateException("Retrieved chunk position " + String.valueOf(pos) + " does not match requested " + String.valueOf(expectedPos)), "Chunk found in invalid location");
        final CrashReportCategory addCategory;
        final CrashReportCategory crashReportCategory = addCategory = crashReport.addCategory("Misplaced Chunk");
        final String name = "Stored Position";
        Objects.requireNonNull(pos);
        addCategory.setDetail(name, pos::toString);
        return new ReportedException(crashReport);
    }
    
    default void reportMisplacedChunk(final ChunkPos pos, final ChunkPos expectedPos, final RegionStorageInfo regionStorageInfo) {
        this.reportChunkLoadFailure(createMisplacedChunkReport(pos, expectedPos), regionStorageInfo, expectedPos);
    }
}
