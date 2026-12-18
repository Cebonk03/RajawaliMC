// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.stats;

import com.mojang.datafixers.util.Pair;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.function.Function;
import java.util.List;
import java.time.Duration;

record FileIOStat(Duration duration, String path, long bytes) {
    public static Summary summary(final Duration duration, final List<FileIOStat> stats) {
        final long l = stats.stream().mapToLong(fileIoStat -> fileIoStat.bytes).sum();
        return new Summary(l, l / (double)duration.getSeconds(), stats.size(), stats.size() / (double)duration.getSeconds(), stats.stream().map((Function<? super Object, ? extends Duration>)FileIOStat::duration).reduce(Duration.ZERO, Duration::plus), stats.stream().filter(fileIoStat -> fileIoStat.path != null).collect(Collectors.groupingBy(fileIoStat -> fileIoStat.path, Collectors.summingLong(fileIoStat -> fileIoStat.bytes))).entrySet().stream().sorted((Comparator<? super Object>)Map.Entry.comparingByValue().reversed()).map(entry -> Pair.of((Object)entry.getKey(), (Object)entry.getValue())).limit(10L).toList());
    }
    
    record Summary(long totalBytes, double bytesPerSecond, long counts, double countsPerSecond, Duration timeSpentInIO, List<Pair<String, Long>> topTenContributorsByTotalBytes) {}
}
