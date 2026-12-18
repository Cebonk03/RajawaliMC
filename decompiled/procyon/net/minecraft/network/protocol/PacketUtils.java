// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol;

import com.mojang.logging.LogUtils;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import net.minecraft.ReportedException;
import net.minecraft.network.PacketProcessor;
import net.minecraft.server.RunningOnDifferentThreadException;
import net.minecraft.network.PacketListener;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;

public class PacketUtils
{
    private static final Logger LOGGER;
    
    public static <T extends PacketListener> void ensureRunningOnSameThread(final Packet<T> packet, final T packetListener, final ServerLevel level) throws RunningOnDifferentThreadException {
        ensureRunningOnSameThread(packet, packetListener, level.getServer().packetProcessor());
    }
    
    public static <T extends PacketListener> void ensureRunningOnSameThread(final Packet<T> packet, final T packetListener, final PacketProcessor processor) throws RunningOnDifferentThreadException {
        if (!processor.isSameThread()) {
            processor.scheduleIfPossible(packetListener, packet);
            throw RunningOnDifferentThreadException.RUNNING_ON_DIFFERENT_THREAD;
        }
    }
    
    public static <T extends PacketListener> ReportedException makeReportedException(final Exception exception, final Packet<T> packet, final T packetListener) {
        if (exception instanceof final ReportedException reportedException) {
            fillCrashReport(reportedException.getReport(), packetListener, packet);
            return reportedException;
        }
        final CrashReport crashReport = CrashReport.forThrowable(exception, "Main thread packet handler");
        fillCrashReport(crashReport, packetListener, packet);
        return new ReportedException(crashReport);
    }
    
    public static <T extends PacketListener> void fillCrashReport(final CrashReport crashReport, final T packetListener, final Packet<T> packet) {
        if (packet != null) {
            final CrashReportCategory crashReportCategory = crashReport.addCategory("Incoming Packet");
            crashReportCategory.setDetail("Type", () -> packet.type().toString());
            crashReportCategory.setDetail("Is Terminal", () -> Boolean.toString(packet.isTerminal()));
            crashReportCategory.setDetail("Is Skippable", () -> Boolean.toString(packet.isSkippable()));
        }
        packetListener.fillCrashReport(crashReport);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
