/*
 * Decompiled with CFR 0.152.
 */
package com.ngxdev.fake;

import com.ngxdev.fake.EmptyChannel;
import io.netty.channel.ChannelFutureListener;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.function.Consumer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FakeNetworkManager
extends Connection {
    static SocketAddress localhost;
    private static transient /* synthetic */ String bgRZwWGjOK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public FakeNetworkManager() {
        super(PacketFlow.SERVERBOUND);
        this.channel = new EmptyChannel(null);
    }

    @Override
    public void send(@NotNull Packet<?> packet) {
    }

    @Override
    public void send(@NotNull Packet<?> packet, @Nullable ChannelFutureListener channelFutureListener) {
    }

    @Override
    public void send(@NotNull Packet<?> packet, @Nullable ChannelFutureListener channelFutureListener, boolean flag) {
    }

    @Override
    public void runOnceConnected(@NotNull Consumer<Connection> action) {
    }

    @Override
    public void flushChannel() {
    }

    @Override
    @NotNull
    public SocketAddress getRemoteAddress() {
        try {
            if (localhost == null) {
                localhost = new InetSocketAddress(InetAddress.getLocalHost(), 0);
            }
            return localhost;
        }
        catch (Throwable e) {
            return null;
        }
    }
}

