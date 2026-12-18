package io.papermc.paper.connection;

import com.destroystokyo.paper.profile.CraftPlayerProfile;
import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.adventure.PaperAdventure;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import net.kyori.adventure.text.Component;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class PaperPlayerLoginConnection extends ReadablePlayerCookieConnectionImpl implements PlayerLoginConnection {
   private final ServerLoginPacketListenerImpl packetListener;

   public PaperPlayerLoginConnection(ServerLoginPacketListenerImpl packetListener) {
      super(packetListener.connection);
      this.packetListener = packetListener;
   }

   @Override
   public @Nullable PlayerProfile getAuthenticatedProfile() {
      return this.packetListener.authenticatedProfile == null ? null : CraftPlayerProfile.asBukkitCopy(this.packetListener.authenticatedProfile);
   }

   @Override
   public @Nullable PlayerProfile getUnsafeProfile() {
      return new CraftPlayerProfile(this.packetListener.requestedUuid, this.packetListener.requestedUsername);
   }

   @Override
   public SocketAddress getAddress() {
      return this.packetListener.connection.channel.remoteAddress();
   }

   @Override
   public InetSocketAddress getClientAddress() {
      return (InetSocketAddress)this.packetListener.connection.getRemoteAddress();
   }

   @Override
   public @Nullable InetSocketAddress getVirtualHost() {
      return this.packetListener.connection.virtualHost;
   }

   @Override
   public @Nullable InetSocketAddress getHAProxyAddress() {
      return this.packetListener.connection.haProxyAddress instanceof InetSocketAddress inetSocketAddress ? inetSocketAddress : null;
   }

   @Override
   public boolean isTransferred() {
      return this.packetListener.transferred;
   }

   @Override
   public void disconnect(Component component) {
      this.packetListener.disconnect(PaperAdventure.asVanilla(component));
   }

   @Override
   public boolean isConnected() {
      return this.packetListener.connection.isConnected();
   }
}
