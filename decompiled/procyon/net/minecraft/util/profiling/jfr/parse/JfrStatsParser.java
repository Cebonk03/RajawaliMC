// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.parse;

import com.mojang.datafixers.util.Pair;
import net.minecraft.util.profiling.jfr.stats.IoSummary;
import java.time.temporal.Temporal;
import java.util.stream.StreamSupport;
import java.util.Spliterators;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.NoSuchElementException;
import java.util.Iterator;
import jdk.jfr.consumer.RecordingFile;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.ArrayList;
import jdk.jfr.consumer.RecordedEvent;
import java.util.stream.Stream;
import net.minecraft.util.profiling.jfr.stats.TickTimeStat;
import net.minecraft.util.profiling.jfr.stats.FpsStat;
import net.minecraft.util.profiling.jfr.stats.ThreadAllocationStat;
import net.minecraft.util.profiling.jfr.stats.GcHeapStat;
import java.time.Duration;
import net.minecraft.util.profiling.jfr.stats.FileIOStat;
import net.minecraft.util.profiling.jfr.stats.ChunkIdentification;
import net.minecraft.util.profiling.jfr.stats.PacketIdentification;
import java.util.Map;
import net.minecraft.util.profiling.jfr.stats.CpuLoadStat;
import net.minecraft.util.profiling.jfr.stats.StructureGenStat;
import net.minecraft.util.profiling.jfr.stats.ChunkGenStat;
import java.util.List;
import java.time.Instant;

public class JfrStatsParser
{
    private Instant recordingStarted;
    private Instant recordingEnded;
    private final List<ChunkGenStat> chunkGenStats;
    private final List<StructureGenStat> structureGenStats;
    private final List<CpuLoadStat> cpuLoadStat;
    private final Map<PacketIdentification, MutableCountAndSize> receivedPackets;
    private final Map<PacketIdentification, MutableCountAndSize> sentPackets;
    private final Map<ChunkIdentification, MutableCountAndSize> readChunks;
    private final Map<ChunkIdentification, MutableCountAndSize> writtenChunks;
    private final List<FileIOStat> fileWrites;
    private final List<FileIOStat> fileReads;
    private int garbageCollections;
    private Duration gcTotalDuration;
    private final List<GcHeapStat> gcHeapStats;
    private final List<ThreadAllocationStat> threadAllocationStats;
    private final List<FpsStat> fps;
    private final List<TickTimeStat> serverTickTimes;
    private Duration worldCreationDuration;
    
    private JfrStatsParser(final Stream<RecordedEvent> events) {
        this.recordingStarted = Instant.EPOCH;
        this.recordingEnded = Instant.EPOCH;
        this.chunkGenStats = new ArrayList<ChunkGenStat>();
        this.structureGenStats = new ArrayList<StructureGenStat>();
        this.cpuLoadStat = new ArrayList<CpuLoadStat>();
        this.receivedPackets = new HashMap<PacketIdentification, MutableCountAndSize>();
        this.sentPackets = new HashMap<PacketIdentification, MutableCountAndSize>();
        this.readChunks = new HashMap<ChunkIdentification, MutableCountAndSize>();
        this.writtenChunks = new HashMap<ChunkIdentification, MutableCountAndSize>();
        this.fileWrites = new ArrayList<FileIOStat>();
        this.fileReads = new ArrayList<FileIOStat>();
        this.gcTotalDuration = Duration.ZERO;
        this.gcHeapStats = new ArrayList<GcHeapStat>();
        this.threadAllocationStats = new ArrayList<ThreadAllocationStat>();
        this.fps = new ArrayList<FpsStat>();
        this.serverTickTimes = new ArrayList<TickTimeStat>();
        this.worldCreationDuration = null;
        this.capture(events);
    }
    
    public static JfrStatsResult parse(final Path file) {
        try {
            JfrStatsResult var4;
            try (final RecordingFile recordingFile = new RecordingFile(file)) {
                final Iterator<RecordedEvent> iterator = new Iterator<RecordedEvent>() {
                    @Override
                    public boolean hasNext() {
                        return recordingFile.hasMoreEvents();
                    }
                    
                    @Override
                    public RecordedEvent next() {
                        if (!this.hasNext()) {
                            throw new NoSuchElementException();
                        }
                        try {
                            return recordingFile.readEvent();
                        }
                        catch (final IOException var2) {
                            throw new UncheckedIOException(var2);
                        }
                    }
                };
                final Stream<RecordedEvent> stream = StreamSupport.stream(Spliterators.spliteratorUnknownSize((Iterator<? extends RecordedEvent>)iterator, 1297), false);
                var4 = new JfrStatsParser(stream).results();
            }
            return var4;
        }
        catch (final IOException var5) {
            throw new UncheckedIOException(var5);
        }
    }
    
    private JfrStatsResult results() {
        final Duration duration = Duration.between(this.recordingStarted, this.recordingEnded);
        return new JfrStatsResult(this.recordingStarted, this.recordingEnded, duration, this.worldCreationDuration, this.fps, this.serverTickTimes, this.cpuLoadStat, GcHeapStat.summary(duration, this.gcHeapStats, this.gcTotalDuration, this.garbageCollections), ThreadAllocationStat.summary(this.threadAllocationStats), collectIoStats(duration, this.receivedPackets), collectIoStats(duration, this.sentPackets), collectIoStats(duration, this.writtenChunks), collectIoStats(duration, this.readChunks), FileIOStat.summary(duration, this.fileWrites), FileIOStat.summary(duration, this.fileReads), this.chunkGenStats, this.structureGenStats);
    }
    
    private void capture(final Stream<RecordedEvent> events) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: aload_0         /* this */
        //     2: invokedynamic   BootstrapMethod #0, accept:(Lnet/minecraft/util/profiling/jfr/parse/JfrStatsParser;)Ljava/util/function/Consumer;
        //     7: invokeinterface java/util/stream/Stream.forEach:(Ljava/util/function/Consumer;)V
        //    12: return         
        //    Signature:
        //  (Ljava/util/stream/Stream<Ljdk/jfr/consumer/RecordedEvent;>;)V
        // 
        // The error that occurred was:
        // 
        // java.lang.NullPointerException: Cannot invoke "com.strobel.assembler.metadata.TypeReference.getSimpleType()" because the return value of "com.strobel.decompiler.ast.Variable.getType()" is null
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.generateNameForVariable(NameVariables.java:252)
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.assignNamesToVariables(NameVariables.java:185)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.nameVariables(AstMethodBodyBuilder.java:1482)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.populateVariables(AstMethodBodyBuilder.java:1411)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:210)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
    
    private void incrementPacket(final RecordedEvent event, final int increment, final Map<PacketIdentification, MutableCountAndSize> packets) {
        packets.computeIfAbsent(PacketIdentification.from(event), packetIdentification -> new MutableCountAndSize()).increment(increment);
    }
    
    private void incrementChunk(final RecordedEvent event, final int increment, final Map<ChunkIdentification, MutableCountAndSize> chunks) {
        chunks.computeIfAbsent(ChunkIdentification.from(event), chunkIdentification -> new MutableCountAndSize()).increment(increment);
    }
    
    private void appendFileIO(final RecordedEvent event, final List<FileIOStat> stats, final String id) {
        stats.add(new FileIOStat(event.getDuration(), event.getString("path"), event.getLong(id)));
    }
    
    private static <T> IoSummary<T> collectIoStats(final Duration recordingDuration, final Map<T, MutableCountAndSize> entries) {
        final List<Pair<T, IoSummary.CountAndSize>> list = entries.entrySet().stream().map(entry -> Pair.of(entry.getKey(), entry.getValue().toCountAndSize())).toList();
        return new IoSummary<T>(recordingDuration, list);
    }
    
    public static final class MutableCountAndSize
    {
        private long count;
        private long totalSize;
        
        public void increment(final int increment) {
            this.totalSize += increment;
            ++this.count;
        }
        
        public IoSummary.CountAndSize toCountAndSize() {
            return new IoSummary.CountAndSize(this.count, this.totalSize);
        }
    }
}
