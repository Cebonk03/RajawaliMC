// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor.cpu;

import java.math.BigDecimal;
import javax.management.MBeanServer;
import java.util.concurrent.TimeUnit;
import me.lucko.spark.paper.common.monitor.MonitoringExecutor;
import javax.management.MBeanServerConnection;
import javax.management.JMX;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;
import me.lucko.spark.paper.common.util.RollingAverage;

public enum CpuMonitor
{
    private static final String OPERATING_SYSTEM_BEAN = "java.lang:type=OperatingSystem";
    private static final OperatingSystemMXBean BEAN;
    private static final RollingAverage SYSTEM_AVERAGE_10_SEC;
    private static final RollingAverage SYSTEM_AVERAGE_1_MIN;
    private static final RollingAverage SYSTEM_AVERAGE_15_MIN;
    private static final RollingAverage PROCESS_AVERAGE_10_SEC;
    private static final RollingAverage PROCESS_AVERAGE_1_MIN;
    private static final RollingAverage PROCESS_AVERAGE_15_MIN;
    
    public static void ensureMonitoring() {
    }
    
    public static double systemLoad() {
        return CpuMonitor.BEAN.getSystemCpuLoad();
    }
    
    public static double systemLoad10SecAvg() {
        return CpuMonitor.SYSTEM_AVERAGE_10_SEC.mean();
    }
    
    public static double systemLoad1MinAvg() {
        return CpuMonitor.SYSTEM_AVERAGE_1_MIN.mean();
    }
    
    public static double systemLoad15MinAvg() {
        return CpuMonitor.SYSTEM_AVERAGE_15_MIN.mean();
    }
    
    public static double processLoad() {
        return CpuMonitor.BEAN.getProcessCpuLoad();
    }
    
    public static double processLoad10SecAvg() {
        return CpuMonitor.PROCESS_AVERAGE_10_SEC.mean();
    }
    
    public static double processLoad1MinAvg() {
        return CpuMonitor.PROCESS_AVERAGE_1_MIN.mean();
    }
    
    public static double processLoad15MinAvg() {
        return CpuMonitor.PROCESS_AVERAGE_15_MIN.mean();
    }
    
    static {
        SYSTEM_AVERAGE_10_SEC = new RollingAverage(10);
        SYSTEM_AVERAGE_1_MIN = new RollingAverage(60);
        SYSTEM_AVERAGE_15_MIN = new RollingAverage(900);
        PROCESS_AVERAGE_10_SEC = new RollingAverage(10);
        PROCESS_AVERAGE_1_MIN = new RollingAverage(60);
        PROCESS_AVERAGE_15_MIN = new RollingAverage(900);
        try {
            final MBeanServer beanServer = ManagementFactory.getPlatformMBeanServer();
            final ObjectName diagnosticBeanName = ObjectName.getInstance("java.lang:type=OperatingSystem");
            BEAN = JMX.newMXBeanProxy(beanServer, diagnosticBeanName, OperatingSystemMXBean.class);
        }
        catch (final Exception e) {
            throw new UnsupportedOperationException("OperatingSystemMXBean is not supported by the system", e);
        }
        MonitoringExecutor.INSTANCE.scheduleAtFixedRate(new RollingAverageCollectionTask(null), 1L, 1L, TimeUnit.SECONDS);
    }
    
    private static final class RollingAverageCollectionTask implements Runnable
    {
        private final RollingAverage[] systemAverages;
        private final RollingAverage[] processAverages;
        
        private RollingAverageCollectionTask() {
            this.systemAverages = new RollingAverage[] { CpuMonitor.SYSTEM_AVERAGE_10_SEC, CpuMonitor.SYSTEM_AVERAGE_1_MIN, CpuMonitor.SYSTEM_AVERAGE_15_MIN };
            this.processAverages = new RollingAverage[] { CpuMonitor.PROCESS_AVERAGE_10_SEC, CpuMonitor.PROCESS_AVERAGE_1_MIN, CpuMonitor.PROCESS_AVERAGE_15_MIN };
        }
        
        @Override
        public void run() {
            final BigDecimal systemCpuLoad = new BigDecimal(CpuMonitor.systemLoad());
            final BigDecimal processCpuLoad = new BigDecimal(CpuMonitor.processLoad());
            if (systemCpuLoad.signum() != -1) {
                for (final RollingAverage average : this.systemAverages) {
                    average.add(systemCpuLoad);
                }
            }
            if (processCpuLoad.signum() != -1) {
                for (final RollingAverage average : this.processAverages) {
                    average.add(processCpuLoad);
                }
            }
        }
    }
    
    public interface OperatingSystemMXBean
    {
        double getSystemCpuLoad();
        
        double getProcessCpuLoad();
    }
}
