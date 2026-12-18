// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import java.util.function.Function;
import java.util.Collections;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.Packet;

record ServerboundCustomPayloadPacket(CustomPacketPayload payload) implements Packet<ServerCommonPacketListener> {
    private static final int MAX_PAYLOAD_SIZE = 32767;
    public static final StreamCodec<FriendlyByteBuf, ServerboundCustomPayloadPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ServerboundCustomPayloadPacket> type() {
        return CommonPacketTypes.SERVERBOUND_CUSTOM_PAYLOAD;
    }
    
    @Override
    public void handle(final ServerCommonPacketListener handler) {
        handler.handleCustomPayload(this);
    }
    
    static {
        STREAM_CODEC = CustomPacketPayload.codec(id -> DiscardedPayload.codec(id, 32767), Collections.emptyList()).map((Function<? super CustomPacketPayload, ? extends ServerboundCustomPayloadPacket>)ServerboundCustomPayloadPacket::new, (Function<? super ServerboundCustomPayloadPacket, ? extends CustomPacketPayload>)ServerboundCustomPayloadPacket::payload);
    }
}
