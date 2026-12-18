package io.papermc.paper.connection;

import java.util.Set;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class PaperPlayerGameConnection extends PaperCommonConnection<ServerGamePacketListenerImpl> implements PlayerGameConnection {
   public PaperPlayerGameConnection(ServerGamePacketListenerImpl serverConfigurationPacketListenerImpl) {
      super(serverConfigurationPacketListenerImpl);
   }

   @Override
   public ClientInformation getClientInformation() {
      return ((ServerGamePacketListenerImpl)super.handle).player.clientInformation();
   }

   @Override
   public void reenterConfiguration() {
      if (!HorriblePlayerLoginEventHack.warnReenterConfiguration(((ServerGamePacketListenerImpl)super.handle).connection)) {
         ((ServerGamePacketListenerImpl)super.handle).switchToConfig();
      }
   }

   @Override
   public Player getPlayer() {
      return ((ServerGamePacketListenerImpl)super.handle).getCraftPlayer();
   }

   @Override
   public void sendPluginMessage(Plugin source, String channel, byte[] message) {
      this.getPlayer().sendPluginMessage(source, channel, message);
   }

   @Override
   public Set<String> getListeningPluginChannels() {
      return this.getPlayer().getListeningPluginChannels();
   }

   @Override
   public boolean isConnected() {
      return this.getPlayer().isConnected();
   }
}
