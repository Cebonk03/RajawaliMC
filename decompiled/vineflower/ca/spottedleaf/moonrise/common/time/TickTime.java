package ca.spottedleaf.moonrise.common.time;

public record TickTime(
   long previousTickStart,
   long scheduledTickStart,
   long tickStart,
   long tickStartCPU,
   long tickEnd,
   long tickEndCPU,
   long intermediateTaskExecutionTime,
   long intermediateTaskExecutionTimeCPU,
   boolean supportCPUTime
) {
   public final long startOvershoot() {
      return this.tickStart - this.scheduledTickStart;
   }

   public final long tickLength() {
      return this.tickEnd - this.tickStart;
   }

   public final long tickCpuTime() {
      return !this.supportCPUTime() ? Long.MIN_VALUE : this.tickEndCPU - this.tickStartCPU;
   }

   public final long differenceFromLastTick(long tickInterval) {
      return this.hasLastTick() ? this.tickStart - this.previousTickStart : Math.max(tickInterval, this.tickLength());
   }

   public boolean hasLastTick() {
      return this.previousTickStart != Long.MIN_VALUE;
   }
}
