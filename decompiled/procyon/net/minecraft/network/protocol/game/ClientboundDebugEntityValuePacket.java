// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.network.protocol.Packet;

record ClientboundDebugEntityValuePacket(int entityId, DebugSubscription.Update<?> update) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundDebugEntityValuePacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundDebugEntityValuePacket> type() {
        return GamePacketTypes.CLIENTBOUND_DEBUG_ENTITY_VALUE;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleDebugEntityValue(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ClientboundDebugEntityValuePacket::entityId, (StreamCodec<? super RegistryFriendlyByteBuf, DebugSubscription.Update<?>>)DebugSubscription.Update.STREAM_CODEC, ClientboundDebugEntityValuePacket::update, ClientboundDebugEntityValuePacket::new);
    }
}
