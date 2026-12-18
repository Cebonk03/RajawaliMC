// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import java.util.function.Function;
import net.minecraft.util.Util;
import com.google.common.collect.Lists;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.Packet;

record ClientboundCustomPayloadPacket(CustomPacketPayload payload) implements Packet<ClientCommonPacketListener> {
    private static final int MAX_PAYLOAD_SIZE = 1048576;
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundCustomPayloadPacket> GAMEPLAY_STREAM_CODEC;
    public static final StreamCodec<FriendlyByteBuf, ClientboundCustomPayloadPacket> CONFIG_STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundCustomPayloadPacket> type() {
        return CommonPacketTypes.CLIENTBOUND_CUSTOM_PAYLOAD;
    }
    
    @Override
    public void handle(final ClientCommonPacketListener handler) {
        handler.handleCustomPayload(this);
    }
    
    static {
        GAMEPLAY_STREAM_CODEC = CustomPacketPayload.codec(location -> DiscardedPayload.codec(location, 1048576), (List<CustomPacketPayload.TypeAndCodec<? super RegistryFriendlyByteBuf, ?>>)Util.make((List<CustomPacketPayload.TypeAndCodec<? super B, ?>>)Lists.newArrayList(new CustomPacketPayload.TypeAndCodec((CustomPacketPayload.Type<T>)BrandPayload.TYPE, (StreamCodec<B, T>)BrandPayload.STREAM_CODEC)), list -> {})).map((Function<? super CustomPacketPayload, ? extends ClientboundCustomPayloadPacket>)ClientboundCustomPayloadPacket::new, (Function<? super ClientboundCustomPayloadPacket, ? extends CustomPacketPayload>)ClientboundCustomPayloadPacket::payload);
        CONFIG_STREAM_CODEC = CustomPacketPayload.codec(id -> DiscardedPayload.codec(id, 1048576), (List<CustomPacketPayload.TypeAndCodec<? super B, ?>>)List.of((CustomPacketPayload.TypeAndCodec<? super B, ?>)new CustomPacketPayload.TypeAndCodec<Object, Object>(BrandPayload.TYPE, BrandPayload.STREAM_CODEC))).map((Function<? super CustomPacketPayload, ? extends ClientboundCustomPayloadPacket>)ClientboundCustomPayloadPacket::new, (Function<? super ClientboundCustomPayloadPacket, ? extends CustomPacketPayload>)ClientboundCustomPayloadPacket::payload);
    }
}
