// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.login.custom.DiscardedQueryAnswerPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.login.custom.CustomQueryAnswerPayload;
import net.minecraft.network.protocol.Packet;

record ServerboundCustomQueryAnswerPacket(int transactionId, CustomQueryAnswerPayload payload) implements Packet<ServerLoginPacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ServerboundCustomQueryAnswerPacket> STREAM_CODEC;
    private static final int MAX_PAYLOAD_SIZE = 1048576;
    
    private static ServerboundCustomQueryAnswerPacket read(final FriendlyByteBuf buffer) {
        final int varInt = buffer.readVarInt();
        return new ServerboundCustomQueryAnswerPacket(varInt, readPayload(varInt, buffer));
    }
    
    private static CustomQueryAnswerPayload readPayload(final int transactionId, final FriendlyByteBuf buffer) {
        final FriendlyByteBuf buf = buffer.readNullable(buf2 -> {
            final int readableBytes = buf2.readableBytes();
            if (readableBytes >= 0 && readableBytes <= 1048576) {
                return new FriendlyByteBuf(buf2.readBytes(readableBytes));
            }
            else {
                throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
            }
        });
        return (buf == null) ? null : new QueryAnswerPayload(buf);
    }
    
    private static CustomQueryAnswerPayload readUnknownPayload(final FriendlyByteBuf buffer) {
        final int i = buffer.readableBytes();
        if (i >= 0 && i <= 1048576) {
            buffer.skipBytes(i);
            return DiscardedQueryAnswerPayload.INSTANCE;
        }
        throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.transactionId);
        buffer.writeNullable(this.payload, (buffer1, value) -> value.write(buffer1));
    }
    
    @Override
    public PacketType<ServerboundCustomQueryAnswerPacket> type() {
        return LoginPacketTypes.SERVERBOUND_CUSTOM_QUERY_ANSWER;
    }
    
    @Override
    public void handle(final ServerLoginPacketListener handler) {
        handler.handleCustomQueryPacket(this);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundCustomQueryAnswerPacket::write, ServerboundCustomQueryAnswerPacket::read);
    }
    
    public static final class QueryAnswerPayload implements CustomQueryAnswerPayload
    {
        public final FriendlyByteBuf buffer;
        
        public QueryAnswerPayload(final FriendlyByteBuf buffer) {
            this.buffer = buffer;
        }
        
        @Override
        public void write(final FriendlyByteBuf buf) {
            buf.writeBytes(this.buffer.copy());
        }
    }
}
