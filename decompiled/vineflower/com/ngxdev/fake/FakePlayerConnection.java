package com.ngxdev.fake;

import io.netty.channel.ChannelFutureListener;
import javax.annotation.Nullable;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

public class FakePlayerConnection extends ServerGamePacketListenerImpl {
   public FakePlayerConnection(MinecraftServer server, Connection connection, ServerPlayer player) {
      super(server, connection, player, CommonListenerCookie.createInitial(player.getGameProfile(), false));
   }

   @Override
   public void send(Packet<?> packet) {
   }

   @Override
   public void send(Packet<?> packet, @Nullable ChannelFutureListener channelFutureListener) {
   }
}
