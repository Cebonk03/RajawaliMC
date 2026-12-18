// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.UUID;
import java.util.Optional;
import net.minecraft.network.protocol.Packet;

record ClientboundResourcePackPopPacket(Optional<UUID> id) implements Packet<ClientCommonPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundResourcePackPopPacket> STREAM_CODEC;
    
    private ClientboundResourcePackPopPacket(final FriendlyByteBuf buffer) {
        this(buffer.readOptional(UUIDUtil.STREAM_CODEC));
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeOptional(this.id, UUIDUtil.STREAM_CODEC);
    }
    
    @Override
    public PacketType<ClientboundResourcePackPopPacket> type() {
        return CommonPacketTypes.CLIENTBOUND_RESOURCE_PACK_POP;
    }
    
    @Override
    public void handle(final ClientCommonPacketListener handler) {
        handler.handleResourcePackPop(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundResourcePackPopPacket::write, ClientboundResourcePackPopPacket::new);
    }
}
