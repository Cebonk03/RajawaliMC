/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.monitor.net;

import java.math.BigDecimal;
import me.lucko.spark.paper.common.monitor.net.NetworkInterfaceAverages;
import me.lucko.spark.paper.common.monitor.net.NetworkMonitor;

final class NetworkMonitor$RollingAverageCollectionTask$$Lambda
implements NetworkInterfaceAverages.RateCalculator {
    private static transient /* synthetic */ String sVfKaJeXFv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NetworkMonitor$RollingAverageCollectionTask$$Lambda() {
    }

    @Override
    public BigDecimal calculate(long l) {
        return NetworkMonitor.RollingAverageCollectionTask.calculateRate(l);
    }
}

