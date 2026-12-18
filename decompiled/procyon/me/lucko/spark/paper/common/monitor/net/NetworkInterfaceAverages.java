// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor.net;

import java.math.BigDecimal;
import me.lucko.spark.paper.common.util.RollingAverage;

public final class NetworkInterfaceAverages
{
    private final RollingAverage rxBytesPerSecond;
    private final RollingAverage txBytesPerSecond;
    private final RollingAverage rxPacketsPerSecond;
    private final RollingAverage txPacketsPerSecond;
    
    NetworkInterfaceAverages(final int windowSize) {
        this.rxBytesPerSecond = new RollingAverage(windowSize);
        this.txBytesPerSecond = new RollingAverage(windowSize);
        this.rxPacketsPerSecond = new RollingAverage(windowSize);
        this.txPacketsPerSecond = new RollingAverage(windowSize);
    }
    
    void accept(final NetworkInterfaceInfo info, final RateCalculator rateCalculator) {
        this.rxBytesPerSecond.add(rateCalculator.calculate(info.getReceivedBytes()));
        this.txBytesPerSecond.add(rateCalculator.calculate(info.getTransmittedBytes()));
        this.rxPacketsPerSecond.add(rateCalculator.calculate(info.getReceivedPackets()));
        this.txPacketsPerSecond.add(rateCalculator.calculate(info.getTransmittedPackets()));
    }
    
    public RollingAverage bytesPerSecond(final Direction direction) {
        switch (NetworkInterfaceAverages.NetworkInterfaceAverages$1.$SwitchMap$me$lucko$spark$common$monitor$net$Direction[direction.ordinal()]) {
            case 1: {
                return this.rxBytesPerSecond();
            }
            case 2: {
                return this.txBytesPerSecond();
            }
            default: {
                throw new AssertionError();
            }
        }
    }
    
    public RollingAverage packetsPerSecond(final Direction direction) {
        switch (NetworkInterfaceAverages.NetworkInterfaceAverages$1.$SwitchMap$me$lucko$spark$common$monitor$net$Direction[direction.ordinal()]) {
            case 1: {
                return this.rxPacketsPerSecond();
            }
            case 2: {
                return this.txPacketsPerSecond();
            }
            default: {
                throw new AssertionError();
            }
        }
    }
    
    public RollingAverage rxBytesPerSecond() {
        return this.rxBytesPerSecond;
    }
    
    public RollingAverage rxPacketsPerSecond() {
        return this.rxPacketsPerSecond;
    }
    
    public RollingAverage txBytesPerSecond() {
        return this.txBytesPerSecond;
    }
    
    public RollingAverage txPacketsPerSecond() {
        return this.txPacketsPerSecond;
    }
    
    interface RateCalculator
    {
        BigDecimal calculate(final long p0);
    }
}
