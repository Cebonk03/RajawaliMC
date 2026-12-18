// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundPaddleBoatPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundPaddleBoatPacket> STREAM_CODEC;
    private final boolean left;
    private final boolean right;
    
    public ServerboundPaddleBoatPacket(final boolean left, final boolean right) {
        this.left = left;
        this.right = right;
    }
    
    private ServerboundPaddleBoatPacket(final FriendlyByteBuf buffer) {
        this.left = buffer.readBoolean();
        this.right = buffer.readBoolean();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.left);
        buffer.writeBoolean(this.right);
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handlePaddleBoat(this);
    }
    
    @Override
    public PacketType<ServerboundPaddleBoatPacket> type() {
        return GamePacketTypes.SERVERBOUND_PADDLE_BOAT;
    }
    
    public boolean getLeft() {
        return this.left;
    }
    
    public boolean getRight() {
        return this.right;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundPaddleBoatPacket::write, ServerboundPaddleBoatPacket::new);
    }
}
