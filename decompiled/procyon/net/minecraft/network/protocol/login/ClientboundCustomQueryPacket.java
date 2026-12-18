// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.login.custom.DiscardedQueryPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.login.custom.CustomQueryPayload;
import net.minecraft.network.protocol.Packet;

record ClientboundCustomQueryPacket(int transactionId, CustomQueryPayload payload) implements Packet<ClientLoginPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundCustomQueryPacket> STREAM_CODEC;
    private static final int MAX_PAYLOAD_SIZE = 1048576;
    
    private ClientboundCustomQueryPacket(final FriendlyByteBuf buffer) {
        this(buffer.readVarInt(), readPayload(buffer.readIdentifier(), buffer));
    }
    
    private static CustomQueryPayload readPayload(final Identifier id, final FriendlyByteBuf buffer) {
        return readUnknownPayload(id, buffer);
    }
    
    private static DiscardedQueryPayload readUnknownPayload(final Identifier id, final FriendlyByteBuf buffer) {
        final int i = buffer.readableBytes();
        if (i >= 0 && i <= 1048576) {
            buffer.skipBytes(i);
            return new DiscardedQueryPayload(id);
        }
        throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.transactionId);
        buffer.writeIdentifier(this.payload.id());
        this.payload.write(buffer);
    }
    
    @Override
    public PacketType<ClientboundCustomQueryPacket> type() {
        return LoginPacketTypes.CLIENTBOUND_CUSTOM_QUERY;
    }
    
    @Override
    public void handle(final ClientLoginPacketListener handler) {
        handler.handleCustomQuery(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundCustomQueryPacket::write, ClientboundCustomQueryPacket::new);
    }
    
    record PlayerInfoChannelPayload(Identifier id, FriendlyByteBuf buffer) implements CustomQueryPayload {
        @Override
        public void write(final FriendlyByteBuf buf) {
            buf.writeBytes(this.buffer.copy());
        }
    }
}
