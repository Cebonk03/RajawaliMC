// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.network;

import org.apache.commons.lang3.StringUtils;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.Event;
import org.bukkit.util.CachedServerIcon;
import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import net.minecraft.server.MinecraftServer;
import javax.annotation.Nullable;
import java.net.InetSocketAddress;

public final class PaperLegacyStatusClient implements StatusClient
{
    private final InetSocketAddress address;
    private final int protocolVersion;
    @Nullable
    private final InetSocketAddress virtualHost;
    
    private PaperLegacyStatusClient(final InetSocketAddress address, final int protocolVersion, @Nullable final InetSocketAddress virtualHost) {
        this.address = address;
        this.protocolVersion = protocolVersion;
        this.virtualHost = virtualHost;
    }
    
    @Override
    public InetSocketAddress getAddress() {
        return this.address;
    }
    
    @Override
    public int getProtocolVersion() {
        return this.protocolVersion;
    }
    
    @Nullable
    @Override
    public InetSocketAddress getVirtualHost() {
        return this.virtualHost;
    }
    
    @Override
    public boolean isLegacy() {
        return true;
    }
    
    public static PaperServerListPingEvent processRequest(final MinecraftServer server, final InetSocketAddress address, final int protocolVersion, @Nullable final InetSocketAddress virtualHost) {
        final PaperServerListPingEvent event = new PaperServerListPingEventImpl(server, new PaperLegacyStatusClient(address, protocolVersion, virtualHost), 127, null);
        server.server.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return null;
        }
        return event;
    }
    
    public static String getMotd(final PaperServerListPingEvent event) {
        return getFirstLine(event.getMotd());
    }
    
    public static String getUnformattedMotd(final PaperServerListPingEvent event) {
        return getFirstLine(StringUtils.remove(PlainTextComponentSerializer.plainText().serialize(event.motd()), '§'));
    }
    
    private static String getFirstLine(final String s) {
        final int pos = s.indexOf(10);
        return (pos >= 0) ? s.substring(0, pos) : s;
    }
}
