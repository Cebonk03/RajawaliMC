/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.util.debugchart.LocalSampleLogger;

public class BandwidthDebugMonitor {
    private final AtomicInteger bytesReceived = new AtomicInteger();
    private final LocalSampleLogger bandwidthLogger;
    private static transient /* synthetic */ String GIxVXHVBzY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BandwidthDebugMonitor(LocalSampleLogger bandwidthLogger) {
        this.bandwidthLogger = bandwidthLogger;
    }

    public void onReceive(int amount) {
        this.bytesReceived.getAndAdd(amount);
    }

    public void tick() {
        this.bandwidthLogger.logSample(this.bytesReceived.getAndSet(0));
    }
}

