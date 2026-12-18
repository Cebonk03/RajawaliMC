package com.destroystokyo.paper.network;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import java.net.InetSocketAddress;
import javax.annotation.Nullable;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.lang3.StringUtils;

public final class PaperLegacyStatusClient implements StatusClient {
   private final InetSocketAddress address;
   private final int protocolVersion;
   @Nullable
   private final InetSocketAddress virtualHost;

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

   @Nullable
   @Override
   public InetSocketAddress getVirtualHost() {
      return this.virtualHost;
   }

   @Override
   public boolean isLegacy() {
      return true;
   }

   public static PaperServerListPingEvent processRequest(
      MinecraftServer server, InetSocketAddress address, int protocolVersion, @Nullable InetSocketAddress virtualHost
   ) {
      PaperServerListPingEvent event = new PaperServerListPingEventImpl(server, new PaperLegacyStatusClient(address, protocolVersion, virtualHost), 127, null);
      server.server.getPluginManager().callEvent(event);
      return event.isCancelled() ? null : event;
   }

   public static String getMotd(PaperServerListPingEvent event) {
      return getFirstLine(event.getMotd());
   }

   public static String getUnformattedMotd(PaperServerListPingEvent event) {
      return getFirstLine(StringUtils.remove(PlainTextComponentSerializer.plainText().serialize(event.motd()), '§'));
   }

   private static String getFirstLine(String s) {
      int pos = s.indexOf(10);
      return pos >= 0 ? s.substring(0, pos) : s;
   }
}
