// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.network.protocol.PacketType;
import java.util.Collection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.network.protocol.Packet;

record ClientboundMapItemDataPacket(MapId mapId, byte scale, boolean locked, Optional<List<MapDecoration>> decorations, Optional<MapItemSavedData.MapPatch> colorPatch) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundMapItemDataPacket> STREAM_CODEC;
    
    public ClientboundMapItemDataPacket(final MapId mapId, final byte scale, final boolean locked, final Collection<MapDecoration> decorations, final MapItemSavedData.MapPatch colorPatch) {
        this(mapId, scale, locked, (Optional<List<MapDecoration>>)((decorations != null) ? Optional.of(List.copyOf((Collection<?>)decorations)) : Optional.empty()), Optional.ofNullable(colorPatch));
    }
    
    @Override
    public PacketType<ClientboundMapItemDataPacket> type() {
        return GamePacketTypes.CLIENTBOUND_MAP_ITEM_DATA;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleMapItemData(this);
    }
    
    public void applyToMap(final MapItemSavedData mapData) {
        final Optional<List<MapDecoration>> decorations = this.decorations;
        Objects.requireNonNull(mapData);
        decorations.ifPresent(mapData::addClientSideDecorations);
        this.colorPatch.ifPresent(mapPatch -> mapPatch.applyToMap(mapData));
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, MapId>)MapId.STREAM_CODEC, ClientboundMapItemDataPacket::mapId, (StreamCodec<? super RegistryFriendlyByteBuf, Byte>)ByteBufCodecs.BYTE, ClientboundMapItemDataPacket::scale, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, ClientboundMapItemDataPacket::locked, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)MapDecoration.STREAM_CODEC.apply(ByteBufCodecs.list()).apply(ByteBufCodecs::optional), ClientboundMapItemDataPacket::decorations, (StreamCodec<? super RegistryFriendlyByteBuf, Optional<MapItemSavedData.MapPatch>>)MapItemSavedData.MapPatch.STREAM_CODEC, ClientboundMapItemDataPacket::colorPatch, ClientboundMapItemDataPacket::new);
    }
}
