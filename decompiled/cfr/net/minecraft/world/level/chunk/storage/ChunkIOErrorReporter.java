/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk.storage;

import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;

public interface ChunkIOErrorReporter {
    public void reportChunkLoadFailure(Throwable var1, RegionStorageInfo var2, ChunkPos var3);

    public void reportChunkSaveFailure(Throwable var1, RegionStorageInfo var2, ChunkPos var3);

    public static ReportedException createMisplacedChunkReport(ChunkPos pos, ChunkPos expectedPos) {
        CrashReport crashReport = CrashReport.forThrowable(new IllegalStateException("Retrieved chunk position " + String.valueOf(pos) + " does not match requested " + String.valueOf(expectedPos)), "Chunk found in invalid location");
        CrashReportCategory crashReportCategory = crashReport.addCategory("Misplaced Chunk");
        crashReportCategory.setDetail("Stored Position", pos::toString);
        return new ReportedException(crashReport);
    }

    default public void reportMisplacedChunk(ChunkPos pos, ChunkPos expectedPos, RegionStorageInfo regionStorageInfo) {
        this.reportChunkLoadFailure(ChunkIOErrorReporter.createMisplacedChunkReport(pos, expectedPos), regionStorageInfo, expectedPos);
    }
}

