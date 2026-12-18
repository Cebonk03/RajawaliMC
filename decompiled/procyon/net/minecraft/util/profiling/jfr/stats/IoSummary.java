// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr.stats;

import java.util.Comparator;
import java.util.function.Function;
import java.time.Duration;
import com.mojang.datafixers.util.Pair;
import java.util.List;

public final class IoSummary<T>
{
    private final CountAndSize totalCountAndSize;
    private final List<Pair<T, CountAndSize>> largestSizeContributors;
    private final Duration recordingDuration;
    
    public IoSummary(final Duration recordingDuration, final List<Pair<T, CountAndSize>> entries) {
        this.recordingDuration = recordingDuration;
        this.totalCountAndSize = entries.stream().map((Function<? super Object, ? extends CountAndSize>)Pair::getSecond).reduce(new CountAndSize(0L, 0L), CountAndSize::add);
        this.largestSizeContributors = entries.stream().sorted(Comparator.comparing((Function<? super Pair<T, CountAndSize>, ?>)Pair::getSecond, (Comparator<? super Object>)CountAndSize.SIZE_THEN_COUNT)).limit(10L).toList();
    }
    
    public double getCountsPerSecond() {
        return this.totalCountAndSize.totalCount / (double)this.recordingDuration.getSeconds();
    }
    
    public double getSizePerSecond() {
        return this.totalCountAndSize.totalSize / (double)this.recordingDuration.getSeconds();
    }
    
    public long getTotalCount() {
        return this.totalCountAndSize.totalCount;
    }
    
    public long getTotalSize() {
        return this.totalCountAndSize.totalSize;
    }
    
    public List<Pair<T, CountAndSize>> largestSizeContributors() {
        return this.largestSizeContributors;
    }
    
    record CountAndSize(long totalCount, long totalSize) {
        static final Comparator<CountAndSize> SIZE_THEN_COUNT;
        
        CountAndSize add(final CountAndSize countAndSize) {
            return new CountAndSize(this.totalCount + countAndSize.totalCount, this.totalSize + countAndSize.totalSize);
        }
        
        public float averageSize() {
            return this.totalSize / (float)this.totalCount;
        }
        
        static {
            SIZE_THEN_COUNT = Comparator.comparing((Function<? super CountAndSize, ? extends Comparable>)CountAndSize::totalSize).thenComparing((Function<? super CountAndSize, ? extends Comparable>)CountAndSize::totalCount).reversed();
        }
    }
}
