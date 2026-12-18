// 
// Decompiled by Procyon v0.6.0
// 

package com.ngxdev.fake;

import java.net.InetSocketAddress;
import java.net.InetAddress;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;
import io.netty.channel.ChannelFutureListener;
import org.jetbrains.annotations.NotNull;
import net.minecraft.network.protocol.Packet;
import io.netty.channel.Channel;
import net.minecraft.network.protocol.PacketFlow;
import java.net.SocketAddress;
import net.minecraft.network.Connection;

public class FakeNetworkManager extends Connection
{
    static SocketAddress localhost;
    
    public FakeNetworkManager() {
        super(PacketFlow.SERVERBOUND);
        this.channel = new EmptyChannel(null);
    }
    
    @Override
    public void send(@NotNull final Packet<?> packet) {
    }
    
    @Override
    public void send(@NotNull final Packet<?> packet, @Nullable final ChannelFutureListener channelFutureListener) {
    }
    
    @Override
    public void send(@NotNull final Packet<?> packet, @Nullable final ChannelFutureListener channelFutureListener, final boolean flag) {
    }
    
    @Override
    public void runOnceConnected(@NotNull final Consumer<Connection> action) {
    }
    
    @Override
    public void flushChannel() {
    }
    
    @NotNull
    @Override
    public SocketAddress getRemoteAddress() {
        try {
            if (FakeNetworkManager.localhost == null) {
                FakeNetworkManager.localhost = new InetSocketAddress(InetAddress.getLocalHost(), 0);
            }
            return FakeNetworkManager.localhost;
        }
        catch (final Throwable e) {
            return null;
        }
    }
}
