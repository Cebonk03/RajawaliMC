// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.serialize;

import java.util.function.ToDoubleFunction;
import java.util.function.BiFunction;
import net.minecraft.util.profiling.jfr.stats.CpuLoadStat;
import java.util.function.BiConsumer;
import net.minecraft.util.profiling.jfr.stats.IoSummary;
import net.minecraft.util.profiling.jfr.stats.FileIOStat;
import java.util.IntSummaryStatistics;
import java.util.stream.IntStream;
import net.minecraft.util.profiling.jfr.stats.FpsStat;
import java.util.DoubleSummaryStatistics;
import net.minecraft.util.profiling.jfr.Percentiles;
import java.util.stream.DoubleStream;
import net.minecraft.util.profiling.jfr.stats.TickTimeStat;
import net.minecraft.util.profiling.jfr.stats.ThreadAllocationStat;
import java.util.Iterator;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.util.profiling.jfr.stats.ChunkGenStat;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import com.google.gson.JsonNull;
import net.minecraft.util.Util;
import java.util.stream.Collector;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Map;
import com.google.gson.JsonArray;
import net.minecraft.util.profiling.jfr.stats.TimedStatSummary;
import net.minecraft.util.profiling.jfr.stats.StructureGenStat;
import java.util.List;
import net.minecraft.util.profiling.jfr.stats.GcHeapStat;
import java.time.Duration;
import com.google.gson.JsonElement;
import net.minecraft.util.profiling.jfr.parse.JfrStatsResult;
import net.minecraft.util.profiling.jfr.stats.ChunkIdentification;
import com.google.gson.JsonObject;
import net.minecraft.util.profiling.jfr.stats.PacketIdentification;
import com.google.gson.LongSerializationPolicy;
import com.google.gson.GsonBuilder;
import com.google.gson.Gson;

public class JfrResultJsonSerializer
{
    private static final String BYTES_PER_SECOND = "bytesPerSecond";
    private static final String COUNT = "count";
    private static final String DURATION_NANOS_TOTAL = "durationNanosTotal";
    private static final String TOTAL_BYTES = "totalBytes";
    private static final String COUNT_PER_SECOND = "countPerSecond";
    final Gson gson;
    
    public JfrResultJsonSerializer() {
        this.gson = new GsonBuilder().setPrettyPrinting().setLongSerializationPolicy(LongSerializationPolicy.DEFAULT).create();
    }
    
    private static void serializePacketId(final PacketIdentification packetIdentification, final JsonObject json) {
        json.addProperty("protocolId", packetIdentification.protocolId());
        json.addProperty("packetId", packetIdentification.packetId());
    }
    
    private static void serializeChunkId(final ChunkIdentification chunkIdentification, final JsonObject json) {
        json.addProperty("level", chunkIdentification.level());
        json.addProperty("dimension", chunkIdentification.dimension());
        json.addProperty("x", chunkIdentification.x());
        json.addProperty("z", chunkIdentification.z());
    }
    
    public String format(final JfrStatsResult result) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("startedEpoch", result.recordingStarted().toEpochMilli());
        jsonObject.addProperty("endedEpoch", result.recordingEnded().toEpochMilli());
        jsonObject.addProperty("durationMs", result.recordingDuration().toMillis());
        final Duration duration = result.worldCreationDuration();
        if (duration != null) {
            jsonObject.addProperty("worldGenDurationMs", duration.toMillis());
        }
        jsonObject.add("heap", this.heap(result.heapSummary()));
        jsonObject.add("cpuPercent", this.cpu(result.cpuLoadStats()));
        jsonObject.add("network", this.network(result));
        jsonObject.add("fileIO", this.fileIO(result));
        jsonObject.add("fps", this.fps(result.fps()));
        jsonObject.add("serverTick", this.serverTicks(result.serverTickTimes()));
        jsonObject.add("threadAllocation", this.threadAllocations(result.threadAllocationSummary()));
        jsonObject.add("chunkGen", this.chunkGen(result.chunkGenSummary()));
        jsonObject.add("structureGen", this.structureGen(result.structureGenStats()));
        return this.gson.toJson(jsonObject);
    }
    
    private JsonElement heap(final GcHeapStat.Summary summary) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("allocationRateBytesPerSecond", summary.allocationRateBytesPerSecond());
        jsonObject.addProperty("gcCount", summary.totalGCs());
        jsonObject.addProperty("gcOverHeadPercent", summary.gcOverHead());
        jsonObject.addProperty("gcTotalDurationMs", summary.gcTotalDuration().toMillis());
        return jsonObject;
    }
    
    private JsonElement structureGen(final List<StructureGenStat> stats) {
        final JsonObject jsonObject = new JsonObject();
        final Optional<TimedStatSummary<StructureGenStat>> optional = TimedStatSummary.summary(stats);
        if (optional.isEmpty()) {
            return jsonObject;
        }
        final TimedStatSummary<StructureGenStat> timedStatSummary = optional.get();
        final JsonArray jsonArray = new JsonArray();
        jsonObject.add("structure", jsonArray);
        stats.stream().collect((Collector<? super Object, ?, Map<Object, List<? super Object>>>)Collectors.groupingBy((Function<? super Object, ?>)StructureGenStat::structureName)).forEach((string, list) -> {
            final Optional<TimedStatSummary<StructureGenStat>> optional2 = TimedStatSummary.summary((List<StructureGenStat>)list);
            if (!optional2.isEmpty()) {
                final TimedStatSummary<StructureGenStat> timedStatSummary2 = optional2.get();
                final JsonObject jsonObject2 = new JsonObject();
                jsonArray.add(jsonObject2);
                jsonObject2.addProperty("name", string);
                jsonObject2.addProperty("count", timedStatSummary2.count());
                jsonObject2.addProperty("durationNanosTotal", timedStatSummary2.totalDuration().toNanos());
                jsonObject2.addProperty("durationNanosAvg", timedStatSummary2.totalDuration().toNanos() / timedStatSummary2.count());
                final JsonObject jsonObject3 = Util.make(new JsonObject(), jsonObject3 -> jsonObject1.add("durationNanosPercentiles", jsonObject3));
                timedStatSummary2.percentilesNanos().forEach((integer, _double) -> jsonObject2.addProperty("p" + integer, (Number)_double));
                final Function<StructureGenStat, JsonElement> function = structureGenStat -> {
                    final JsonObject jsonObject4 = new JsonObject();
                    jsonObject4.addProperty("durationNanos", structureGenStat.duration().toNanos());
                    jsonObject4.addProperty("chunkPosX", structureGenStat.chunkPos().x);
                    jsonObject4.addProperty("chunkPosZ", structureGenStat.chunkPos().z);
                    jsonObject4.addProperty("structureName", structureGenStat.structureName());
                    jsonObject4.addProperty("level", structureGenStat.level());
                    jsonObject4.addProperty("success", structureGenStat.success());
                    return jsonObject4;
                };
                jsonObject.add("fastest", function.apply(timedStatSummary.fastest()));
                jsonObject.add("slowest", function.apply(timedStatSummary.slowest()));
                jsonObject.add("secondSlowest", (timedStatSummary.secondSlowest() != null) ? function.apply(timedStatSummary.secondSlowest()) : JsonNull.INSTANCE);
            }
            return;
        });
        return jsonObject;
    }
    
    private JsonElement chunkGen(final List<Pair<ChunkStatus, TimedStatSummary<ChunkGenStat>>> summary) {
        final JsonObject jsonObject = new JsonObject();
        if (summary.isEmpty()) {
            return jsonObject;
        }
        jsonObject.addProperty("durationNanosTotal", summary.stream().mapToDouble(pair1 -> (double)pair1.getSecond().totalDuration().toNanos()).sum());
        final JsonArray jsonArray = Util.make(new JsonArray(), jsonArray1 -> jsonObject.add("status", jsonArray1));
        for (final Pair<ChunkStatus, TimedStatSummary<ChunkGenStat>> pair : summary) {
            final TimedStatSummary<ChunkGenStat> timedStatSummary = pair.getSecond();
            final JsonObject object = new JsonObject();
            final JsonArray obj = jsonArray;
            Objects.requireNonNull(obj);
            final JsonObject jsonObject2 = Util.make(object, obj::add);
            jsonObject2.addProperty("state", pair.getFirst().toString());
            jsonObject2.addProperty("count", timedStatSummary.count());
            jsonObject2.addProperty("durationNanosTotal", timedStatSummary.totalDuration().toNanos());
            jsonObject2.addProperty("durationNanosAvg", timedStatSummary.totalDuration().toNanos() / timedStatSummary.count());
            final JsonObject jsonObject3 = Util.make(new JsonObject(), jsonObject3 -> jsonObject1.add("durationNanosPercentiles", jsonObject3));
            timedStatSummary.percentilesNanos().forEach((integer, _double) -> jsonObject2.addProperty("p" + integer, (Number)_double));
            final Function<ChunkGenStat, JsonElement> function = (Function<ChunkGenStat, JsonElement>)(chunkGenStat -> {
                final JsonObject jsonObject4 = new JsonObject();
                jsonObject4.addProperty("durationNanos", chunkGenStat.duration().toNanos());
                jsonObject4.addProperty("level", chunkGenStat.level());
                jsonObject4.addProperty("chunkPosX", chunkGenStat.chunkPos().x);
                jsonObject4.addProperty("chunkPosZ", chunkGenStat.chunkPos().z);
                jsonObject4.addProperty("worldPosX", chunkGenStat.worldPos().x());
                jsonObject4.addProperty("worldPosZ", chunkGenStat.worldPos().z());
                return jsonObject4;
            });
            jsonObject2.add("fastest", function.apply(timedStatSummary.fastest()));
            jsonObject2.add("slowest", function.apply(timedStatSummary.slowest()));
            jsonObject2.add("secondSlowest", (timedStatSummary.secondSlowest() != null) ? function.apply(timedStatSummary.secondSlowest()) : JsonNull.INSTANCE);
        }
        return jsonObject;
    }
    
    private JsonElement threadAllocations(final ThreadAllocationStat.Summary summary) {
        final JsonArray jsonArray = new JsonArray();
        summary.allocationsPerSecondByThread().forEach((string, _double) -> jsonArray.add(Util.make(new JsonObject(), jsonObject -> {
            jsonObject.addProperty("thread", string);
            jsonObject.addProperty("bytesPerSecond", _double);
        })));
        return jsonArray;
    }
    
    private JsonElement serverTicks(final List<TickTimeStat> stats) {
        if (stats.isEmpty()) {
            return JsonNull.INSTANCE;
        }
        final JsonObject jsonObject = new JsonObject();
        final double[] doubles = stats.stream().mapToDouble(tickTimeStat -> tickTimeStat.currentAverage().toNanos() / 1000000.0).toArray();
        final DoubleSummaryStatistics doubleSummaryStatistics = DoubleStream.of(doubles).summaryStatistics();
        jsonObject.addProperty("minMs", doubleSummaryStatistics.getMin());
        jsonObject.addProperty("averageMs", doubleSummaryStatistics.getAverage());
        jsonObject.addProperty("maxMs", doubleSummaryStatistics.getMax());
        final Map<Integer, Double> map = Percentiles.evaluate(doubles);
        map.forEach((integer, _double) -> jsonObject.addProperty("p" + integer, (Number)_double));
        return jsonObject;
    }
    
    private JsonElement fps(final List<FpsStat> stats) {
        if (stats.isEmpty()) {
            return JsonNull.INSTANCE;
        }
        final JsonObject jsonObject = new JsonObject();
        final int[] ints = stats.stream().mapToInt(FpsStat::fps).toArray();
        final IntSummaryStatistics intSummaryStatistics = IntStream.of(ints).summaryStatistics();
        jsonObject.addProperty("minFPS", intSummaryStatistics.getMin());
        jsonObject.addProperty("averageFPS", intSummaryStatistics.getAverage());
        jsonObject.addProperty("maxFPS", intSummaryStatistics.getMax());
        final Map<Integer, Double> map = Percentiles.evaluate(ints);
        map.forEach((integer, _double) -> jsonObject.addProperty("p" + integer, (Number)_double));
        return jsonObject;
    }
    
    private JsonElement fileIO(final JfrStatsResult result) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.add("write", this.fileIoSummary(result.fileWrites()));
        jsonObject.add("read", this.fileIoSummary(result.fileReads()));
        jsonObject.add("chunksRead", this.ioSummary(result.readChunks(), JfrResultJsonSerializer::serializeChunkId));
        jsonObject.add("chunksWritten", this.ioSummary(result.writtenChunks(), JfrResultJsonSerializer::serializeChunkId));
        return jsonObject;
    }
    
    private JsonElement fileIoSummary(final FileIOStat.Summary summary) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("totalBytes", summary.totalBytes());
        jsonObject.addProperty("count", summary.counts());
        jsonObject.addProperty("bytesPerSecond", summary.bytesPerSecond());
        jsonObject.addProperty("countPerSecond", summary.countsPerSecond());
        final JsonArray jsonArray = new JsonArray();
        jsonObject.add("topContributors", jsonArray);
        summary.topTenContributorsByTotalBytes().forEach(pair -> {
            final JsonObject jsonObject2 = new JsonObject();
            jsonArray.add(jsonObject2);
            jsonObject2.addProperty("path", pair.getFirst());
            jsonObject2.addProperty("totalBytes", pair.getSecond());
            return;
        });
        return jsonObject;
    }
    
    private JsonElement network(final JfrStatsResult result) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.add("sent", this.ioSummary(result.sentPacketsSummary(), JfrResultJsonSerializer::serializePacketId));
        jsonObject.add("received", this.ioSummary(result.receivedPacketsSummary(), JfrResultJsonSerializer::serializePacketId));
        return jsonObject;
    }
    
    private <T> JsonElement ioSummary(final IoSummary<T> ioSummary, final BiConsumer<T, JsonObject> serializer) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("totalBytes", ioSummary.getTotalSize());
        jsonObject.addProperty("count", ioSummary.getTotalCount());
        jsonObject.addProperty("bytesPerSecond", ioSummary.getSizePerSecond());
        jsonObject.addProperty("countPerSecond", ioSummary.getCountsPerSecond());
        final JsonArray jsonArray = new JsonArray();
        jsonObject.add("topContributors", jsonArray);
        ioSummary.largestSizeContributors().forEach(pair -> {
            final JsonObject jsonObject2 = new JsonObject();
            jsonArray.add(jsonObject2);
            final Object first = pair.getFirst();
            final IoSummary.CountAndSize countAndSize = pair.getSecond();
            serializer.accept(first, jsonObject2);
            jsonObject2.addProperty("totalBytes", countAndSize.totalSize());
            jsonObject2.addProperty("count", countAndSize.totalCount());
            jsonObject2.addProperty("averageSize", countAndSize.averageSize());
            return;
        });
        return jsonObject;
    }
    
    private JsonElement cpu(final List<CpuLoadStat> stats) {
        final JsonObject jsonObject = new JsonObject();
        final BiFunction<List<CpuLoadStat>, ToDoubleFunction<CpuLoadStat>, JsonObject> biFunction = (BiFunction<List<CpuLoadStat>, ToDoubleFunction<CpuLoadStat>, JsonObject>)((list, toDoubleFunction) -> {
            final JsonObject jsonObject2 = new JsonObject();
            final DoubleSummaryStatistics doubleSummaryStatistics = list.stream().mapToDouble(toDoubleFunction).summaryStatistics();
            jsonObject2.addProperty("min", doubleSummaryStatistics.getMin());
            jsonObject2.addProperty("average", doubleSummaryStatistics.getAverage());
            jsonObject2.addProperty("max", doubleSummaryStatistics.getMax());
            return jsonObject2;
        });
        jsonObject.add("jvm", biFunction.apply(stats, CpuLoadStat::jvm));
        jsonObject.add("userJvm", biFunction.apply(stats, CpuLoadStat::userJvm));
        jsonObject.add("system", biFunction.apply(stats, CpuLoadStat::system));
        return jsonObject;
    }
}
