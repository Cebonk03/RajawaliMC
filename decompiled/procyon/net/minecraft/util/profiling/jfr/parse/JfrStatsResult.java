// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.parse;

import net.minecraft.util.profiling.jfr.serialize.JfrResultJsonSerializer;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.util.profiling.jfr.stats.TimedStat;
import java.util.stream.Collector;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Map;
import net.minecraft.util.profiling.jfr.stats.TimedStatSummary;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.profiling.jfr.stats.StructureGenStat;
import net.minecraft.util.profiling.jfr.stats.ChunkGenStat;
import net.minecraft.util.profiling.jfr.stats.FileIOStat;
import net.minecraft.util.profiling.jfr.stats.ChunkIdentification;
import net.minecraft.util.profiling.jfr.stats.PacketIdentification;
import net.minecraft.util.profiling.jfr.stats.IoSummary;
import net.minecraft.util.profiling.jfr.stats.ThreadAllocationStat;
import net.minecraft.util.profiling.jfr.stats.GcHeapStat;
import net.minecraft.util.profiling.jfr.stats.CpuLoadStat;
import net.minecraft.util.profiling.jfr.stats.TickTimeStat;
import net.minecraft.util.profiling.jfr.stats.FpsStat;
import java.util.List;
import java.time.Duration;
import java.time.Instant;

record JfrStatsResult(Instant recordingStarted, Instant recordingEnded, Duration recordingDuration, Duration worldCreationDuration, List<FpsStat> fps, List<TickTimeStat> serverTickTimes, List<CpuLoadStat> cpuLoadStats, GcHeapStat.Summary heapSummary, ThreadAllocationStat.Summary threadAllocationSummary, IoSummary<PacketIdentification> receivedPacketsSummary, IoSummary<PacketIdentification> sentPacketsSummary, IoSummary<ChunkIdentification> writtenChunks, IoSummary<ChunkIdentification> readChunks, FileIOStat.Summary fileWrites, FileIOStat.Summary fileReads, List<ChunkGenStat> chunkGenStats, List<StructureGenStat> structureGenStats) {
    public List<Pair<ChunkStatus, TimedStatSummary<ChunkGenStat>>> chunkGenSummary() {
        final Map<ChunkStatus, List<ChunkGenStat>> map = this.chunkGenStats.stream().collect((Collector<? super Object, ?, Map<ChunkStatus, List<ChunkGenStat>>>)Collectors.groupingBy((Function<? super Object, ? extends ChunkStatus>)ChunkGenStat::status));
        return map.entrySet().stream().map(entry -> Pair.of((Object)entry.getKey(), TimedStatSummary.summary(entry.getValue()))).filter(pair -> pair.getSecond().isPresent()).map(pair -> Pair.of((Object)pair.getFirst(), (Object)pair.getSecond().get())).sorted(Comparator.comparing(pair -> pair.getSecond().totalDuration()).reversed()).toList();
    }
    
    public String asJson() {
        return new JfrResultJsonSerializer().format(this);
    }
}
