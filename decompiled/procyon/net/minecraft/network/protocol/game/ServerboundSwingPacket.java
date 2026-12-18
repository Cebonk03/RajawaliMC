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

public class ServerboundSwingPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundSwingPacket> STREAM_CODEC;
    private final InteractionHand hand;
    
    public ServerboundSwingPacket(final InteractionHand hand) {
        this.hand = hand;
    }
    
    private ServerboundSwingPacket(final FriendlyByteBuf buffer) {
        this.hand = buffer.readEnum(InteractionHand.class);
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeEnum(this.hand);
    }
    
    @Override
    public PacketType<ServerboundSwingPacket> type() {
        return GamePacketTypes.SERVERBOUND_SWING;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleAnimate(this);
    }
    
    public InteractionHand getHand() {
        return this.hand;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundSwingPacket::write, ServerboundSwingPacket::new);
    }
}
