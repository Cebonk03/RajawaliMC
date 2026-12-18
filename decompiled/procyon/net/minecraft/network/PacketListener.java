// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import net.minecraft.network.chat.Component;
import net.minecraft.ReportedException;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;

public interface PacketListener
{
    PacketFlow flow();
    
    ConnectionProtocol protocol();
    
    void onDisconnect(final DisconnectionDetails p0);
    
    default void onPacketError(final Packet packet, final Exception exception) throws ReportedException {
        throw PacketUtils.makeReportedException(exception, packet, this);
    }
    
    default DisconnectionDetails createDisconnectionInfo(final Component reason, final Throwable error) {
        return new DisconnectionDetails(reason);
    }
    
    boolean isAcceptingMessages();
    
    default boolean shouldHandleMessage(final Packet<?> packet) {
        return this.isAcceptingMessages();
    }
    
    default void fillCrashReport(final CrashReport crashReport) {
        final CrashReportCategory crashReportCategory = crashReport.addCategory("Connection");
        crashReportCategory.setDetail("Protocol", () -> this.protocol().id());
        crashReportCategory.setDetail("Flow", () -> this.flow().toString());
        this.fillListenerSpecificCrashDetails(crashReport, crashReportCategory);
    }
    
    default void fillListenerSpecificCrashDetails(final CrashReport crashReport, final CrashReportCategory category) {
    }
}
