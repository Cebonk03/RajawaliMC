// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.configuration;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.resources.Identifier;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.RegistrySynchronization;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.protocol.Packet;

record ClientboundRegistryDataPacket(ResourceKey<? extends Registry<?>> registry, List<RegistrySynchronization.PackedRegistryEntry> entries) implements Packet<ClientConfigurationPacketListener> {
    private static final StreamCodec<ByteBuf, ResourceKey<? extends Registry<?>>> REGISTRY_KEY_STREAM_CODEC;
    public static final StreamCodec<FriendlyByteBuf, ClientboundRegistryDataPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundRegistryDataPacket> type() {
        return ConfigurationPacketTypes.CLIENTBOUND_REGISTRY_DATA;
    }
    
    @Override
    public void handle(final ClientConfigurationPacketListener handler) {
        handler.handleRegistryData(this);
    }
    
    static {
        REGISTRY_KEY_STREAM_CODEC = Identifier.STREAM_CODEC.map((Function<? super Identifier, ? extends ResourceKey<? extends Registry<?>>>)ResourceKey::createRegistryKey, (Function<? super ResourceKey<? extends Registry<?>>, ? extends Identifier>)ResourceKey::identifier);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, ResourceKey<? extends Registry<?>>>)ClientboundRegistryDataPacket.REGISTRY_KEY_STREAM_CODEC, ClientboundRegistryDataPacket::registry, (StreamCodec<? super FriendlyByteBuf, List>)RegistrySynchronization.PackedRegistryEntry.STREAM_CODEC.apply((StreamCodec.CodecOperation<ByteBuf, RegistrySynchronization.PackedRegistryEntry, T2>)ByteBufCodecs.list()), ClientboundRegistryDataPacket::entries, ClientboundRegistryDataPacket::new);
    }
}
