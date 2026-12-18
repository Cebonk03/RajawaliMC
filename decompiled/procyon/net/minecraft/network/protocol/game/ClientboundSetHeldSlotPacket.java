// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

record ClientboundSetHeldSlotPacket(int slot) implements Packet<ClientGamePacketListener> {
    public static final StreamCodec<ByteBuf, ClientboundSetHeldSlotPacket> STREAM_CODEC;
    
    @Override
    public PacketType<ClientboundSetHeldSlotPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_HELD_SLOT;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetHeldSlot(this);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.VAR_INT, ClientboundSetHeldSlotPacket::slot, ClientboundSetHeldSlotPacket::new);
    }
}
