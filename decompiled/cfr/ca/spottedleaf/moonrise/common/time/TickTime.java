/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.common.time;

public record TickTime(long previousTickStart, long scheduledTickStart, long tickStart, long tickStartCPU, long tickEnd, long tickEndCPU, long intermediateTaskExecutionTime, long intermediateTaskExecutionTimeCPU, boolean supportCPUTime) {
    private static transient /* synthetic */ String sBtfVTQjiX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public final long startOvershoot() {
        return this.tickStart - this.scheduledTickStart;
    }

    public final long tickLength() {
        return this.tickEnd - this.tickStart;
    }

    public final long tickCpuTime() {
        if (!this.supportCPUTime()) {
            return Long.MIN_VALUE;
        }
        return this.tickEndCPU - this.tickStartCPU;
    }

    public final long differenceFromLastTick(long tickInterval) {
        if (this.hasLastTick()) {
            return this.tickStart - this.previousTickStart;
        }
        return Math.max(tickInterval, this.tickLength());
    }

    public boolean hasLastTick() {
        return this.previousTickStart != Long.MIN_VALUE;
    }
}

