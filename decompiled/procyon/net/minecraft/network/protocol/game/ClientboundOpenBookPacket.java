// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundOpenBookPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundOpenBookPacket> STREAM_CODEC;
    private final InteractionHand hand;
    
    public ClientboundOpenBookPacket(final InteractionHand hand) {
        this.hand = hand;
    }
    
    private ClientboundOpenBookPacket(final FriendlyByteBuf buffer) {
        this.hand = buffer.readEnum(InteractionHand.class);
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeEnum(this.hand);
    }
    
    @Override
    public PacketType<ClientboundOpenBookPacket> type() {
        return GamePacketTypes.CLIENTBOUND_OPEN_BOOK;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleOpenBook(this);
    }
    
    public InteractionHand getHand() {
        return this.hand;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundOpenBookPacket::write, ClientboundOpenBookPacket::new);
    }
}
