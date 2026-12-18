// 
// Decompiled by Procyon v0.6.0
// 

package com.ngxdev.fake;

import javax.annotation.Nullable;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

public class FakePlayerConnection extends ServerGamePacketListenerImpl
{
    public FakePlayerConnection(final MinecraftServer server, final Connection connection, final ServerPlayer player) {
        super(server, connection, player, CommonListenerCookie.createInitial(player.getGameProfile(), false));
    }
    
    @Override
    public void send(final Packet<?> packet) {
    }
    
    @Override
    public void send(final Packet<?> packet, @Nullable final ChannelFutureListener channelFutureListener) {
    }
}
