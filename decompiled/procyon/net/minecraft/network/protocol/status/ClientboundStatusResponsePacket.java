// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.status;

import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.google.gson.JsonElement;
import net.minecraft.resources.RegistryOps;
import net.minecraft.network.protocol.Packet;

record ClientboundStatusResponsePacket(ServerStatus status) implements Packet<ClientStatusPacketListener> {
    private static final RegistryOps<JsonElement> OPS;
    public static final StreamCodec<ByteBuf, ClientboundStatusResponsePacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundStatusResponsePacket> type() {
        return StatusPacketTypes.CLIENTBOUND_STATUS_RESPONSE;
    }
    
    @Override
    public void handle(final ClientStatusPacketListener handler) {
        handler.handleStatusResponse(this);
    }
    
    static {
        OPS = RegistryAccess.EMPTY.createSerializationContext((DynamicOps<JsonElement>)JsonOps.INSTANCE);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, ServerStatus>)ByteBufCodecs.lenientJson(32767).apply((StreamCodec.CodecOperation<ByteBuf, JsonElement, T1>)ByteBufCodecs.fromCodec(ClientboundStatusResponsePacket.OPS, (Codec<O>)ServerStatus.CODEC)), ClientboundStatusResponsePacket::status, ClientboundStatusResponsePacket::new);
    }
}
