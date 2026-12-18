package ca.spottedleaf.moonrise.common.time;

import ca.spottedleaf.concurrentutil.util.TimeUtil;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class TickData {
   private final long interval;
   private final ArrayDeque<TickTime> timeData = new ArrayDeque<>();

   public TickData(long intervalNS) {
      this.interval = intervalNS;
   }

   public void addDataFrom(TickTime time) {
      long start = time.tickStart();

      TickTime first;
      while ((first = this.timeData.peekFirst()) != null && start - first.tickEnd() > this.interval) {
         this.timeData.pollFirst();
      }

      this.timeData.add(time);
   }

   private static double median(long[] arr, int fromIndex, int toIndex) {
      int len = toIndex - fromIndex;
      int middle = fromIndex + (len >>> 1);
      return (len & 1) == 0 ? (arr[middle - 1] + arr[middle]) / 2.0 : arr[middle];
   }

   private static TickData.SegmentData computeSegmentData(long[] arr, int fromIndex, int toIndex, boolean inverse) {
      int len = toIndex - fromIndex;
      long sum = 0L;
      double median = median(arr, fromIndex, toIndex);
      long min = Long.MAX_VALUE;
      long max = Long.MIN_VALUE;

      for (int i = fromIndex; i < toIndex; i++) {
         long val = arr[i];
         sum += val;
         min = Math.min(min, val);
         max = Math.max(max, val);
      }

      return inverse
         ? new TickData.SegmentData(len, len / (sum / 1.0E9), 1.0E9 / median, 1.0E9 / max, 1.0E9 / min)
         : new TickData.SegmentData(len, (double)sum / len, median, min, max);
   }

   private static TickData.SegmentedAverage computeSegmentedAverage(
      long[] data,
      int allStart,
      int allEnd,
      int percent99BestStart,
      int percent99BestEnd,
      int percent95BestStart,
      int percent95BestEnd,
      int percent1WorstStart,
      int percent1WorstEnd,
      int percent5WorstStart,
      int percent5WorstEnd,
      boolean inverse
   ) {
      return new TickData.SegmentedAverage(
         computeSegmentData(data, allStart, allEnd, inverse),
         computeSegmentData(data, percent99BestStart, percent99BestEnd, inverse),
         computeSegmentData(data, percent95BestStart, percent95BestEnd, inverse),
         computeSegmentData(data, percent1WorstStart, percent1WorstEnd, inverse),
         computeSegmentData(data, percent5WorstStart, percent5WorstEnd, inverse),
         data
      );
   }

   public Double getTPSAverage(TickTime inProgress, long tickInterval) {
      if (this.timeData.isEmpty() && inProgress == null) {
         return null;
      }

      long totalTimeBetweenTicks = 0L;
      int collectedTicks = this.timeData.size();
      if (inProgress != null) {
         collectedTicks++;
         totalTimeBetweenTicks += inProgress.differenceFromLastTick(tickInterval);
      }

      for (TickTime time : this.timeData) {
         totalTimeBetweenTicks += time.differenceFromLastTick(tickInterval);
      }

      return collectedTicks / (totalTimeBetweenTicks / 1.0E9);
   }

   public TickData.MSPTData getMSPTData(TickTime inProgress, long tickInterval) {
      if (this.timeData.isEmpty() && inProgress == null) {
         return null;
      }

      long totalTimeTicking = 0L;
      long[] timePerTickDataRaw = new long[this.timeData.size() + (inProgress != null ? 1 : 0)];
      int index = 0;

      for (TickTime time : this.timeData) {
         long totalLength = time.tickLength() + time.intermediateTaskExecutionTime();
         totalTimeTicking += totalLength;
         timePerTickDataRaw[index++] = totalLength;
      }

      if (inProgress != null) {
         long totalLength = inProgress.tickLength() + inProgress.intermediateTaskExecutionTime();
         totalTimeTicking += totalLength;
         timePerTickDataRaw[index++] = totalLength;
      }

      return new TickData.MSPTData((double)totalTimeTicking / timePerTickDataRaw.length * 1.0E-6, timePerTickDataRaw);
   }

   public TickData.TickReportData generateTickReport(TickTime inProgress, long endTime, long tickInterval) {
      if (this.timeData.isEmpty() && inProgress == null) {
         return null;
      }

      List<TickTime> allData = new ArrayList<>(this.timeData);
      if (inProgress != null) {
         allData.add(inProgress);
      }

      long intervalStart = allData.get(0).tickStart();
      long intervalEnd = allData.get(allData.size() - 1).tickEnd();
      long totalTimeOverInterval = 0L;
      long measureStart = endTime - this.interval;
      int i = 0;

      for (int len = allData.size(); i < len; i++) {
         TickTime time = allData.get(i);
         if (TimeUtil.compareTimes(time.tickStart(), measureStart) < 0) {
            long diff = time.tickEnd() - measureStart;
            if (diff > 0L) {
               totalTimeOverInterval += diff;
            }
         } else {
            totalTimeOverInterval += time.tickLength();
         }
      }

      i = allData.size();
      long[] tickStartToStartDifferences = new long[i];
      long[] timePerTickDataRaw = new long[i];
      long[] missingCPUTimeDataRaw = new long[i];
      long totalTimeTicking = 0L;
      int ix = 0;

      for (TickTime time : allData) {
         tickStartToStartDifferences[ix] = time.differenceFromLastTick(tickInterval);
         long timePerTick = timePerTickDataRaw[ix] = time.tickLength() + time.intermediateTaskExecutionTime();
         if (time.supportCPUTime()) {
            missingCPUTimeDataRaw[ix] = Math.max(0L, timePerTick - (time.tickCpuTime() + time.intermediateTaskExecutionTimeCPU()));
         }

         ix++;
         totalTimeTicking += timePerTick;
      }

      Arrays.sort(tickStartToStartDifferences);
      Arrays.sort(timePerTickDataRaw);
      Arrays.sort(missingCPUTimeDataRaw);
      int allStart = 0;
      int allEnd = i;
      int percent95BestStart = 0;
      int percent95BestEnd = i == 1 ? 1 : (int)(0.95 * i);
      int percent99BestStart = 0;
      int percent99BestEnd = i == 1 ? 1 : (int)(0.99 * i);
      int percent1WorstStart = (int)(0.99 * i);
      int percent1WorstEnd = i;
      int percent5WorstStart = (int)(0.95 * i);
      int percent5WorstEnd = i;
      TickData.SegmentedAverage tpsData = computeSegmentedAverage(
         tickStartToStartDifferences,
         0,
         allEnd,
         0,
         percent99BestEnd,
         0,
         percent95BestEnd,
         percent1WorstStart,
         percent1WorstEnd,
         percent5WorstStart,
         percent5WorstEnd,
         true
      );
      TickData.SegmentedAverage timePerTickData = computeSegmentedAverage(
         timePerTickDataRaw,
         0,
         allEnd,
         0,
         percent99BestEnd,
         0,
         percent95BestEnd,
         percent1WorstStart,
         percent1WorstEnd,
         percent5WorstStart,
         percent5WorstEnd,
         false
      );
      TickData.SegmentedAverage missingCPUTimeData = computeSegmentedAverage(
         missingCPUTimeDataRaw,
         0,
         allEnd,
         0,
         percent99BestEnd,
         0,
         percent95BestEnd,
         percent1WorstStart,
         percent1WorstEnd,
         percent5WorstStart,
         percent5WorstEnd,
         false
      );
      double utilisation = (double)totalTimeOverInterval / this.interval;
      return new TickData.TickReportData(i, intervalStart, intervalEnd, totalTimeTicking, utilisation, tpsData, timePerTickData, missingCPUTimeData);
   }

   public record MSPTData(double avg, long[] rawData) {
   }

   public record SegmentData(int count, double average, double median, double least, double greatest) {
   }

   public record SegmentedAverage(
      TickData.SegmentData segmentAll,
      TickData.SegmentData segment99PercentBest,
      TickData.SegmentData segment95PercentBest,
      TickData.SegmentData segment5PercentWorst,
      TickData.SegmentData segment1PercentWorst,
      long[] rawData
   ) {
   }

   public record TickReportData(
      int collectedTicks,
      long collectedTickIntervalStart,
      long collectedTickIntervalEnd,
      long totalTimeTicking,
      double utilisation,
      TickData.SegmentedAverage tpsData,
      TickData.SegmentedAverage timePerTickData,
      TickData.SegmentedAverage missingCPUTimeData
   ) {
   }
}
