package com.universeprojects.util.tick;

public final class TickTimes {
   private final long[] times;

   public TickTimes(int length) {
      this.times = new long[length];
   }

   public void add(int index, long time) {
      this.times[index % this.times.length] = time;
   }

   public long[] getTimes() {
      return (long[])this.times.clone();
   }

   public double getAverage() {
      long total = 0L;

      for (long value : this.times) {
         total += value;
      }

      return (double)total / this.times.length * 1.0E-6;
   }
}
