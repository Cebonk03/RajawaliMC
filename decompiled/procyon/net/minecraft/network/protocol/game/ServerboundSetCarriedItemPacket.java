// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundSetCarriedItemPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundSetCarriedItemPacket> STREAM_CODEC;
    private final int slot;
    
    public ServerboundSetCarriedItemPacket(final int slot) {
        this.slot = slot;
    }
    
    private ServerboundSetCarriedItemPacket(final FriendlyByteBuf buffer) {
        this.slot = buffer.readShort();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeShort(this.slot);
    }
    
    @Override
    public PacketType<ServerboundSetCarriedItemPacket> type() {
        return GamePacketTypes.SERVERBOUND_SET_CARRIED_ITEM;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleSetCarriedItem(this);
    }
    
    public int getSlot() {
        return this.slot;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundSetCarriedItemPacket::write, ServerboundSetCarriedItemPacket::new);
    }
}
