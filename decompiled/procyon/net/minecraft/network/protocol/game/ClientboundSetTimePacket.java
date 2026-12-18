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

record ClientboundSetTimePacket(long gameTime, long dayTime, boolean tickDayTime) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetTimePacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundSetTimePacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_TIME;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetTime(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, Long>)ByteBufCodecs.LONG, ClientboundSetTimePacket::gameTime, (StreamCodec<? super FriendlyByteBuf, Long>)ByteBufCodecs.LONG, ClientboundSetTimePacket::dayTime, (StreamCodec<? super FriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, ClientboundSetTimePacket::tickDayTime, ClientboundSetTimePacket::new);
    }
}
