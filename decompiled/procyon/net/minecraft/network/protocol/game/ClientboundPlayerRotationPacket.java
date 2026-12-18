// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ClientboundPlayerRotationPacket(float yRot, boolean relativeY, float xRot, boolean relativeX) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerRotationPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundPlayerRotationPacket> type() {
        return GamePacketTypes.CLIENTBOUND_PLAYER_ROTATION;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleRotatePlayer(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, ClientboundPlayerRotationPacket::yRot, (StreamCodec<? super FriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, ClientboundPlayerRotationPacket::relativeY, (StreamCodec<? super FriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, ClientboundPlayerRotationPacket::xRot, (StreamCodec<? super FriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, ClientboundPlayerRotationPacket::relativeX, ClientboundPlayerRotationPacket::new);
    }
}
