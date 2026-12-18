// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor.net;

import java.util.function.Supplier;
import java.math.RoundingMode;
import java.util.Iterator;
import java.math.BigDecimal;
import me.lucko.spark.paper.common.monitor.MonitoringExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Collections;
import java.util.regex.Pattern;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public enum NetworkMonitor
{
    private static final AtomicReference<Map<String, NetworkInterfaceInfo>> SYSTEM;
    private static final Pattern INTERFACES_TO_IGNORE;
    private static final Map<String, NetworkInterfaceAverages> SYSTEM_AVERAGES;
    private static final int POLL_INTERVAL = 60;
    private static final int WINDOW_SIZE_SECONDS;
    private static final int WINDOW_SIZE;
    
    public static void ensureMonitoring() {
    }
    
    public static Map<String, NetworkInterfaceInfo> systemTotals() {
        final Map<String, NetworkInterfaceInfo> values = NetworkMonitor.SYSTEM.get();
        return (values == null) ? Collections.emptyMap() : values;
    }
    
    public static Map<String, NetworkInterfaceAverages> systemAverages() {
        return Collections.unmodifiableMap((Map<? extends String, ? extends NetworkInterfaceAverages>)NetworkMonitor.SYSTEM_AVERAGES);
    }
    
    static {
        SYSTEM = new AtomicReference<Map<String, NetworkInterfaceInfo>>();
        INTERFACES_TO_IGNORE = Pattern.compile("^(veth\\w+)|(br-\\w+)$");
        SYSTEM_AVERAGES = new ConcurrentHashMap<String, NetworkInterfaceAverages>();
        WINDOW_SIZE_SECONDS = (int)TimeUnit.MINUTES.toSeconds(15L);
        WINDOW_SIZE = NetworkMonitor.WINDOW_SIZE_SECONDS / 60;
        MonitoringExecutor.INSTANCE.scheduleAtFixedRate(new RollingAverageCollectionTask(null), 1L, 60L, TimeUnit.SECONDS);
    }
    
    private static final class RollingAverageCollectionTask implements Runnable
    {
        private static final BigDecimal POLL_INTERVAL_DECIMAL;
        
        @Override
        public void run() {
            final Map<String, NetworkInterfaceInfo> values = pollAndDiff(NetworkInterfaceInfo::pollSystem, NetworkMonitor.SYSTEM);
            if (values != null) {
                submit(NetworkMonitor.SYSTEM_AVERAGES, values);
            }
        }
        
        private static void submit(final Map<String, NetworkInterfaceAverages> rollingAveragesMap, final Map<String, NetworkInterfaceInfo> values) {
            for (final String key : values.keySet()) {
                if (!NetworkMonitor.INTERFACES_TO_IGNORE.matcher(key).matches()) {
                    rollingAveragesMap.computeIfAbsent(key, k -> new NetworkInterfaceAverages(NetworkMonitor.WINDOW_SIZE));
                }
            }
            for (final Map.Entry<String, NetworkInterfaceAverages> entry : rollingAveragesMap.entrySet()) {
                final String interfaceName = entry.getKey();
                final NetworkInterfaceAverages rollingAvgs = entry.getValue();
                final NetworkInterfaceInfo info = values.getOrDefault(interfaceName, NetworkInterfaceInfo.ZERO);
                rollingAvgs.accept(info, RollingAverageCollectionTask::calculateRate);
            }
        }
        
        private static BigDecimal calculateRate(final long value) {
            return BigDecimal.valueOf(value).divide(RollingAverageCollectionTask.POLL_INTERVAL_DECIMAL, RoundingMode.HALF_UP);
        }
        
        private static Map<String, NetworkInterfaceInfo> pollAndDiff(final Supplier<Map<String, NetworkInterfaceInfo>> poller, final AtomicReference<Map<String, NetworkInterfaceInfo>> valueReference) {
            final Map<String, NetworkInterfaceInfo> latest = poller.get();
            final Map<String, NetworkInterfaceInfo> previous = valueReference.getAndUpdate(prev -> {
                if (prev == null && latest.isEmpty()) {
                    return null;
                }
                else {
                    return latest;
                }
            });
            if (previous == null) {
                return null;
            }
            return NetworkInterfaceInfo.difference(latest, previous);
        }
        
        static {
            POLL_INTERVAL_DECIMAL = BigDecimal.valueOf(60L);
        }
    }
}
