// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dedicated;

import net.minecraft.server.level.ServerLevel;
import java.util.TimerTask;
import java.util.Timer;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import java.nio.file.Path;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import net.minecraft.server.Bootstrap;
import net.minecraft.ReportType;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import com.google.common.collect.Streams;
import net.minecraft.world.level.gamerules.GameRules;
import java.util.Locale;
import com.mojang.logging.LogUtils;
import net.minecraft.util.Util;
import net.minecraft.util.TimeUtil;
import org.slf4j.Logger;

public class ServerWatchdog implements Runnable
{
    private static final Logger LOGGER;
    private static final long MAX_SHUTDOWN_TIME = 10000L;
    private static final int SHUTDOWN_STATUS = 1;
    private final DedicatedServer server;
    private final long maxTickTimeNanos;
    
    public ServerWatchdog(final DedicatedServer server) {
        this.server = server;
        this.maxTickTimeNanos = server.getMaxTickLength() * TimeUtil.NANOSECONDS_PER_MILLISECOND;
    }
    
    @Override
    public void run() {
        while (this.server.isRunning()) {
            final long nextTickTime = this.server.getNextTickTime();
            final long nanos = Util.getNanos();
            final long l = nanos - nextTickTime;
            if (l > this.maxTickTimeNanos) {
                ServerWatchdog.LOGGER.error(LogUtils.FATAL_MARKER, "A single server tick took {} seconds (should be max {})", String.format(Locale.ROOT, "%.2f", l / (float)TimeUtil.NANOSECONDS_PER_SECOND), String.format(Locale.ROOT, "%.2f", this.server.tickRateManager().millisecondsPerTick() / TimeUtil.MILLISECONDS_PER_SECOND));
                ServerWatchdog.LOGGER.error(LogUtils.FATAL_MARKER, "Considering it to be crashed, server will forcibly shutdown.");
                final CrashReport crashReport = createWatchdogCrashReport("Watching Server", this.server.getRunningThread().threadId());
                this.server.fillSystemReport(crashReport.getSystemReport());
                final CrashReportCategory crashReportCategory = crashReport.addCategory("Performance stats");
                crashReportCategory.setDetail("Random tick rate", () -> this.server.getWorldData().getGameRules().getAsString(GameRules.RANDOM_TICK_SPEED));
                crashReportCategory.setDetail("Level stats", () -> Streams.stream((Iterable)this.server.getAllLevels()).map(level -> String.valueOf(level.dimension().identifier()) + ": " + level.getWatchdogStats()).collect((Collector<? super Object, ?, String>)Collectors.joining(",\n")));
                Bootstrap.realStdoutPrintln("Crash report:\n" + crashReport.getFriendlyReport(ReportType.CRASH));
                final Path path = this.server.getServerDirectory().resolve("crash-reports").resolve("crash-" + Util.getFilenameFormattedDateTime() + "-server.txt");
                if (crashReport.saveToFile(path, ReportType.CRASH)) {
                    ServerWatchdog.LOGGER.error("This crash report has been saved to: {}", path.toAbsolutePath());
                }
                else {
                    ServerWatchdog.LOGGER.error("We were unable to save this crash report to disk.");
                }
                this.exit();
            }
            try {
                Thread.sleep((nextTickTime + this.maxTickTimeNanos - nanos) / TimeUtil.NANOSECONDS_PER_MILLISECOND);
            }
            catch (final InterruptedException ex) {}
        }
    }
    
    public static CrashReport createWatchdogCrashReport(final String title, final long threadId) {
        final ThreadMXBean threadMxBean = ManagementFactory.getThreadMXBean();
        final ThreadInfo[] threadInfos = threadMxBean.dumpAllThreads(true, true);
        final StringBuilder stringBuilder = new StringBuilder();
        final Error error = new Error("Watchdog");
        for (final ThreadInfo threadInfo : threadInfos) {
            if (threadInfo.getThreadId() == threadId) {
                error.setStackTrace(threadInfo.getStackTrace());
            }
            stringBuilder.append(threadInfo);
            stringBuilder.append("\n");
        }
        final CrashReport crashReport = new CrashReport(title, error);
        final CrashReportCategory crashReportCategory = crashReport.addCategory("Thread Dump");
        crashReportCategory.setDetail("Threads", stringBuilder);
        return crashReport;
    }
    
    private void exit() {
        try {
            final Timer timer = new Timer();
            timer.schedule(new TimerTask(this) {
                @Override
                public void run() {
                    Runtime.getRuntime().halt(1);
                }
            }, 10000L);
            System.exit(1);
        }
        catch (final Throwable var2) {
            Runtime.getRuntime().halt(1);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
