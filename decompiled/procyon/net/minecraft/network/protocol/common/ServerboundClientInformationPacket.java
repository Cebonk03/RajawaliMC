// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.network.protocol.Packet;

record ServerboundClientInformationPacket(ClientInformation information) implements Packet<ServerCommonPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundClientInformationPacket> STREAM_CODEC;
    
    private ServerboundClientInformationPacket(final FriendlyByteBuf buffer) {
        this(new ClientInformation(buffer));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        this.information.write(buffer);
    }
    
    @Override
    public PacketType<ServerboundClientInformationPacket> type() {
        return CommonPacketTypes.SERVERBOUND_CLIENT_INFORMATION;
    }
    
    @Override
    public void handle(final ServerCommonPacketListener handler) {
        handler.handleClientInformation(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundClientInformationPacket::write, ServerboundClientInformationPacket::new);
    }
}
