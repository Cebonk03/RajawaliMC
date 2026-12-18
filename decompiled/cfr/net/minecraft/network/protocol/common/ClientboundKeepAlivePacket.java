/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.protocol.common;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.CommonPacketTypes;

public class ClientboundKeepAlivePacket
implements Packet<ClientCommonPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundKeepAlivePacket> STREAM_CODEC = Packet.codec(ClientboundKeepAlivePacket::write, ClientboundKeepAlivePacket::new);
    private final long id;
    private static transient /* synthetic */ String yNEhUEfOsX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ClientboundKeepAlivePacket(long id) {
        this.id = id;
    }

    private ClientboundKeepAlivePacket(FriendlyByteBuf buffer) {
        this.id = buffer.readLong();
    }

    private void write(FriendlyByteBuf buffer) {
        buffer.writeLong(this.id);
    }

    @Override
    public PacketType<ClientboundKeepAlivePacket> type() {
        return CommonPacketTypes.CLIENTBOUND_KEEP_ALIVE;
    }

    @Override
    public void handle(ClientCommonPacketListener handler) {
        handler.handleKeepAlive(this);
    }

    public long getId() {
        return this.id;
    }
}

