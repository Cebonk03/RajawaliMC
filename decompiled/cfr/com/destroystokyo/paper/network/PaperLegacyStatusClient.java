/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.network;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import com.destroystokyo.paper.network.PaperServerListPingEventImpl;
import com.destroystokyo.paper.network.StatusClient;
import java.net.InetSocketAddress;
import javax.annotation.Nullable;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.lang3.StringUtils;

public final class PaperLegacyStatusClient
implements StatusClient {
    private final InetSocketAddress address;
    private final int protocolVersion;
    @Nullable
    private final InetSocketAddress virtualHost;
    private static transient /* synthetic */ String xciOmtfUun = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperLegacyStatusClient(InetSocketAddress address, int protocolVersion, @Nullable InetSocketAddress virtualHost) {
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

    @Override
    @Nullable
    public InetSocketAddress getVirtualHost() {
        return this.virtualHost;
    }

    @Override
    public boolean isLegacy() {
        return true;
    }

    public static PaperServerListPingEvent processRequest(MinecraftServer server, InetSocketAddress address, int protocolVersion, @Nullable InetSocketAddress virtualHost) {
        PaperServerListPingEventImpl event = new PaperServerListPingEventImpl(server, new PaperLegacyStatusClient(address, protocolVersion, virtualHost), 127, null);
        server.server.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return null;
        }
        return event;
    }

    public static String getMotd(PaperServerListPingEvent event) {
        return PaperLegacyStatusClient.getFirstLine(event.getMotd());
    }

    public static String getUnformattedMotd(PaperServerListPingEvent event) {
        return PaperLegacyStatusClient.getFirstLine(StringUtils.remove(PlainTextComponentSerializer.plainText().serialize(event.motd()), '\u00a7'));
    }

    private static String getFirstLine(String s) {
        int pos = s.indexOf(10);
        return pos >= 0 ? s.substring(0, pos) : s;
    }
}

