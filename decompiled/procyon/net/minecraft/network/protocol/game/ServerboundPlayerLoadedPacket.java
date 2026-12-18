// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ServerboundPlayerLoadedPacket() implements Packet<ServerGamePacketListener> {
    public static final StreamCodec<ByteBuf, ServerboundPlayerLoadedPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ServerboundPlayerLoadedPacket> type() {
        return GamePacketTypes.SERVERBOUND_PLAYER_LOADED;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleAcceptPlayerLoad(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.unit(new ServerboundPlayerLoadedPacket());
    }
}
