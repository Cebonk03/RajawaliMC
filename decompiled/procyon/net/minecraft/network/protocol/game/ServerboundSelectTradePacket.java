// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundSelectTradePacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundSelectTradePacket> STREAM_CODEC;
    private final int item;
    
    public ServerboundSelectTradePacket(final int item) {
        this.item = item;
    }
    
    private ServerboundSelectTradePacket(final FriendlyByteBuf buffer) {
        this.item = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.item);
    }
    
    @Override
    public PacketType<ServerboundSelectTradePacket> type() {
        return GamePacketTypes.SERVERBOUND_SELECT_TRADE;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleSelectTrade(this);
    }
    
    public int getItem() {
        return this.item;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundSelectTradePacket::write, ServerboundSelectTradePacket::new);
    }
}
