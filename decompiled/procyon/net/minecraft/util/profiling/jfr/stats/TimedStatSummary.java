// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.stats;

import net.minecraft.util.profiling.jfr.Percentiles;
import java.util.function.Function;
import java.util.Comparator;
import java.util.Optional;
import java.util.List;
import java.time.Duration;
import java.util.Map;

record TimedStatSummary<T extends TimedStat>(T fastest, T slowest, T secondSlowest, int count, Map<Integer, Double> percentilesNanos, Duration totalDuration) {
    public static <T extends TimedStat> Optional<TimedStatSummary<T>> summary(final List<T> stats) {
        if (stats.isEmpty()) {
            return Optional.empty();
        }
        final List<T> list = stats.stream().sorted(Comparator.comparing((Function<? super T, ? extends Comparable>)TimedStat::duration)).toList();
        final Duration duration = list.stream().map((Function<? super Object, ? extends Duration>)TimedStat::duration).reduce(Duration::plus).orElse(Duration.ZERO);
        final T timedStat = list.getFirst();
        final T timedStat2 = list.getLast();
        final T timedStat3 = (T)((list.size() > 1) ? ((T)list.get(list.size() - 2)) : null);
        final int size = list.size();
        final Map<Integer, Double> map = Percentiles.evaluate(list.stream().mapToLong(timedStat3 -> timedStat3.duration().toNanos()).toArray());
        return Optional.of(new TimedStatSummary<T>(timedStat, timedStat2, timedStat3, size, map, duration));
    }
}
