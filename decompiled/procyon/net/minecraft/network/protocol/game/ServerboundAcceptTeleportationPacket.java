// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundAcceptTeleportationPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundAcceptTeleportationPacket> STREAM_CODEC;
    private final int id;
    
    public ServerboundAcceptTeleportationPacket(final int id) {
        this.id = id;
    }
    
    private ServerboundAcceptTeleportationPacket(final FriendlyByteBuf buffer) {
        this.id = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.id);
    }
    
    @Override
    public PacketType<ServerboundAcceptTeleportationPacket> type() {
        return GamePacketTypes.SERVERBOUND_ACCEPT_TELEPORTATION;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleAcceptTeleportPacket(this);
    }
    
    public int getId() {
        return this.id;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundAcceptTeleportationPacket::write, ServerboundAcceptTeleportationPacket::new);
    }
}
