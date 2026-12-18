// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.common;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundUpdateTagsPacket implements Packet<ClientCommonPacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundUpdateTagsPacket> STREAM_CODEC;
    private final Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload> tags;
    
    public ClientboundUpdateTagsPacket(final Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload> tags) {
        this.tags = tags;
    }
    
    private ClientboundUpdateTagsPacket(final FriendlyByteBuf buffer) {
        this.tags = (Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload>)buffer.readMap(FriendlyByteBuf::readRegistryKey, TagNetworkSerialization.NetworkPayload::read);
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeMap(this.tags, FriendlyByteBuf::writeResourceKey, (buffer1, value) -> value.write(buffer1));
    }
    
    @Override
    public PacketType<ClientboundUpdateTagsPacket> type() {
        return CommonPacketTypes.CLIENTBOUND_UPDATE_TAGS;
    }
    
    @Override
    public void handle(final ClientCommonPacketListener handler) {
        handler.handleUpdateTags(this);
    }
    
    public Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload> getTags() {
        return this.tags;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundUpdateTagsPacket::write, ClientboundUpdateTagsPacket::new);
    }
}
