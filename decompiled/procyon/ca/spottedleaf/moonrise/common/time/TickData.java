// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.time;

import java.util.List;
import java.util.Arrays;
import ca.spottedleaf.concurrentutil.util.TimeUtil;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ArrayDeque;

public final class TickData
{
    private final long interval;
    private final ArrayDeque<TickTime> timeData;
    
    public TickData(final long intervalNS) {
        this.timeData = new ArrayDeque<TickTime>();
        this.interval = intervalNS;
    }
    
    public void addDataFrom(final TickTime time) {
        final long start = time.tickStart();
        TickTime first;
        while ((first = this.timeData.peekFirst()) != null && start - first.tickEnd() > this.interval) {
            this.timeData.pollFirst();
        }
        this.timeData.add(time);
    }
    
    private static double median(final long[] arr, final int fromIndex, final int toIndex) {
        final int len = toIndex - fromIndex;
        final int middle = fromIndex + (len >>> 1);
        if ((len & 0x1) == 0x0) {
            return (arr[middle - 1] + arr[middle]) / 2.0;
        }
        return (double)arr[middle];
    }
    
    private static SegmentData computeSegmentData(final long[] arr, final int fromIndex, final int toIndex, final boolean inverse) {
        final int len = toIndex - fromIndex;
        long sum = 0L;
        final double median = median(arr, fromIndex, toIndex);
        long min = Long.MAX_VALUE;
        long max = Long.MIN_VALUE;
        for (int i = fromIndex; i < toIndex; ++i) {
            final long val = arr[i];
            sum += val;
            min = Math.min(min, val);
            max = Math.max(max, val);
        }
        if (inverse) {
            return new SegmentData(len, len / (sum / 1.0E9), 1.0E9 / median, 1.0E9 / max, 1.0E9 / min);
        }
        return new SegmentData(len, sum / (double)len, median, (double)min, (double)max);
    }
    
    private static SegmentedAverage computeSegmentedAverage(final long[] data, final int allStart, final int allEnd, final int percent99BestStart, final int percent99BestEnd, final int percent95BestStart, final int percent95BestEnd, final int percent1WorstStart, final int percent1WorstEnd, final int percent5WorstStart, final int percent5WorstEnd, final boolean inverse) {
        return new SegmentedAverage(computeSegmentData(data, allStart, allEnd, inverse), computeSegmentData(data, percent99BestStart, percent99BestEnd, inverse), computeSegmentData(data, percent95BestStart, percent95BestEnd, inverse), computeSegmentData(data, percent1WorstStart, percent1WorstEnd, inverse), computeSegmentData(data, percent5WorstStart, percent5WorstEnd, inverse), data);
    }
    
    public Double getTPSAverage(final TickTime inProgress, final long tickInterval) {
        if (this.timeData.isEmpty() && inProgress == null) {
            return null;
        }
        long totalTimeBetweenTicks = 0L;
        int collectedTicks = this.timeData.size();
        if (inProgress != null) {
            ++collectedTicks;
            totalTimeBetweenTicks += inProgress.differenceFromLastTick(tickInterval);
        }
        for (final TickTime time : this.timeData) {
            totalTimeBetweenTicks += time.differenceFromLastTick(tickInterval);
        }
        return collectedTicks / (totalTimeBetweenTicks / 1.0E9);
    }
    
    public MSPTData getMSPTData(final TickTime inProgress, final long tickInterval) {
        if (this.timeData.isEmpty() && inProgress == null) {
            return null;
        }
        long totalTimeTicking = 0L;
        final long[] timePerTickDataRaw = new long[this.timeData.size() + ((inProgress != null) ? 1 : 0)];
        int index = 0;
        for (final TickTime time : this.timeData) {
            final long totalLength = time.tickLength() + time.intermediateTaskExecutionTime();
            totalTimeTicking += totalLength;
            timePerTickDataRaw[index++] = totalLength;
        }
        if (inProgress != null) {
            final long totalLength2 = inProgress.tickLength() + inProgress.intermediateTaskExecutionTime();
            totalTimeTicking += totalLength2;
            timePerTickDataRaw[index++] = totalLength2;
        }
        return new MSPTData(totalTimeTicking / (double)timePerTickDataRaw.length * 1.0E-6, timePerTickDataRaw);
    }
    
    public TickReportData generateTickReport(final TickTime inProgress, final long endTime, final long tickInterval) {
        if (this.timeData.isEmpty() && inProgress == null) {
            return null;
        }
        final List<TickTime> allData = new ArrayList<TickTime>(this.timeData);
        if (inProgress != null) {
            allData.add(inProgress);
        }
        final long intervalStart = allData.get(0).tickStart();
        final long intervalEnd = allData.get(allData.size() - 1).tickEnd();
        long totalTimeOverInterval = 0L;
        final long measureStart = endTime - this.interval;
        for (int i = 0, len = allData.size(); i < len; ++i) {
            final TickTime time = allData.get(i);
            if (TimeUtil.compareTimes(time.tickStart(), measureStart) < 0) {
                final long diff = time.tickEnd() - measureStart;
                if (diff > 0L) {
                    totalTimeOverInterval += diff;
                }
            }
            else {
                totalTimeOverInterval += time.tickLength();
            }
        }
        final int collectedTicks = allData.size();
        final long[] tickStartToStartDifferences = new long[collectedTicks];
        final long[] timePerTickDataRaw = new long[collectedTicks];
        final long[] missingCPUTimeDataRaw = new long[collectedTicks];
        long totalTimeTicking = 0L;
        int j = 0;
        for (final TickTime time2 : allData) {
            tickStartToStartDifferences[j] = time2.differenceFromLastTick(tickInterval);
            final long[] array = timePerTickDataRaw;
            final int n = j;
            final long n2 = time2.tickLength() + time2.intermediateTaskExecutionTime();
            array[n] = n2;
            final long timePerTick = n2;
            if (time2.supportCPUTime()) {
                missingCPUTimeDataRaw[j] = Math.max(0L, timePerTick - (time2.tickCpuTime() + time2.intermediateTaskExecutionTimeCPU()));
            }
            ++j;
            totalTimeTicking += timePerTick;
        }
        Arrays.sort(tickStartToStartDifferences);
        Arrays.sort(timePerTickDataRaw);
        Arrays.sort(missingCPUTimeDataRaw);
        final int allStart = 0;
        final int allEnd = collectedTicks;
        final int percent95BestStart = 0;
        final int percent95BestEnd = (collectedTicks == 1) ? 1 : ((int)(0.95 * collectedTicks));
        final int percent99BestStart = 0;
        final int percent99BestEnd = (collectedTicks == 1) ? 1 : ((int)(0.99 * collectedTicks));
        final int percent1WorstStart = (int)(0.99 * collectedTicks);
        final int percent1WorstEnd = collectedTicks;
        final int percent5WorstStart = (int)(0.95 * collectedTicks);
        final int percent5WorstEnd = collectedTicks;
        final SegmentedAverage tpsData = computeSegmentedAverage(tickStartToStartDifferences, 0, allEnd, 0, percent99BestEnd, 0, percent95BestEnd, percent1WorstStart, percent1WorstEnd, percent5WorstStart, percent5WorstEnd, true);
        final SegmentedAverage timePerTickData = computeSegmentedAverage(timePerTickDataRaw, 0, allEnd, 0, percent99BestEnd, 0, percent95BestEnd, percent1WorstStart, percent1WorstEnd, percent5WorstStart, percent5WorstEnd, false);
        final SegmentedAverage missingCPUTimeData = computeSegmentedAverage(missingCPUTimeDataRaw, 0, allEnd, 0, percent99BestEnd, 0, percent95BestEnd, percent1WorstStart, percent1WorstEnd, percent5WorstStart, percent5WorstEnd, false);
        final double utilisation = totalTimeOverInterval / (double)this.interval;
        return new TickReportData(collectedTicks, intervalStart, intervalEnd, totalTimeTicking, utilisation, tpsData, timePerTickData, missingCPUTimeData);
    }
    
    record MSPTData(double avg, long[] rawData) {}
    
    record TickReportData(int collectedTicks, long collectedTickIntervalStart, long collectedTickIntervalEnd, long totalTimeTicking, double utilisation, SegmentedAverage tpsData, SegmentedAverage timePerTickData, SegmentedAverage missingCPUTimeData) {}
    
    record SegmentedAverage(SegmentData segmentAll, SegmentData segment99PercentBest, SegmentData segment95PercentBest, SegmentData segment5PercentWorst, SegmentData segment1PercentWorst, long[] rawData) {}
    
    record SegmentData(int count, double average, double median, double least, double greatest) {}
}
