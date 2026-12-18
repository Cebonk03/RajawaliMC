// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import net.minecraft.util.debugchart.LocalSampleLogger;
import java.util.concurrent.atomic.AtomicInteger;

public class BandwidthDebugMonitor
{
    private final AtomicInteger bytesReceived;
    private final LocalSampleLogger bandwidthLogger;
    
    public BandwidthDebugMonitor(final LocalSampleLogger bandwidthLogger) {
        this.bytesReceived = new AtomicInteger();
        this.bandwidthLogger = bandwidthLogger;
    }
    
    public void onReceive(final int amount) {
        this.bytesReceived.getAndAdd(amount);
    }
    
    public void tick() {
        this.bandwidthLogger.logSample(this.bytesReceived.getAndSet(0));
    }
}
