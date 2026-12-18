/*
 * Decompiled with CFR 0.152.
 */
package co.aikar.timings;

import co.aikar.timings.Timing;
import co.aikar.timings.TimingData;
import co.aikar.timings.TimingHandler;
import co.aikar.timings.TimingHistory;
import co.aikar.timings.TimingIdentifier;
import co.aikar.timings.Timings;
import co.aikar.timings.TimingsManager;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval=true)
public class FullServerTickHandler
extends TimingHandler {
    private static final TimingIdentifier IDENTITY = new TimingIdentifier("Minecraft", "Full Server Tick", null);
    final TimingData minuteData = new TimingData(this.id);
    double avgFreeMemory = -1.0;
    double avgUsedMemory = -1.0;
    private static transient /* synthetic */ String oeveCtudHo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    FullServerTickHandler() {
        super(IDENTITY);
        TimingsManager.TIMING_MAP.put(IDENTITY, this);
    }

    @Override
    @NotNull
    public Timing startTiming() {
        if (TimingsManager.needsFullReset) {
            TimingsManager.resetTimings();
        } else if (TimingsManager.needsRecheckEnabled) {
            TimingsManager.recheckEnabled();
        }
        return super.startTiming();
    }

    @Override
    public void stopTiming() {
        super.stopTiming();
        if (!this.isEnabled()) {
            return;
        }
        if (TimingHistory.timedTicks % 20L == 0L) {
            Runtime runtime = Runtime.getRuntime();
            double usedMemory = runtime.totalMemory() - runtime.freeMemory();
            double freeMemory = (double)runtime.maxMemory() - usedMemory;
            this.avgFreeMemory = this.avgFreeMemory == -1.0 ? freeMemory : this.avgFreeMemory * 0.9833333333333333 + freeMemory * 0.016666666666666666;
            this.avgUsedMemory = this.avgUsedMemory == -1.0 ? usedMemory : this.avgUsedMemory * 0.9833333333333333 + usedMemory * 0.016666666666666666;
        }
        long start = System.nanoTime();
        TimingsManager.tick();
        long diff = System.nanoTime() - start;
        TimingsManager.TIMINGS_TICK.addDiff(diff, null);
        this.record.setCurTickCount(this.record.getCurTickCount() - 1);
        this.minuteData.setCurTickTotal(this.record.getCurTickTotal());
        this.minuteData.setCurTickCount(1);
        boolean violated = this.isViolated();
        this.minuteData.processTick(violated);
        TimingsManager.TIMINGS_TICK.processTick(violated);
        this.processTick(violated);
        if (TimingHistory.timedTicks % 1200L == 0L) {
            TimingsManager.MINUTE_REPORTS.add(new TimingHistory.MinuteReport());
            TimingHistory.resetTicks(false);
            this.minuteData.reset();
        }
        if (TimingHistory.timedTicks % (long)Timings.getHistoryInterval() == 0L) {
            TimingsManager.HISTORY.add(new TimingHistory());
            TimingsManager.resetTimings();
        }
    }

    boolean isViolated() {
        return this.record.getCurTickTotal() > 50000000L;
    }
}

