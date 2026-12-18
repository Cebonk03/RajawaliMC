// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.PacketType;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundTeleportToEntityPacket implements Packet<ServerGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundTeleportToEntityPacket> STREAM_CODEC;
    private final UUID uuid;
    
    public ServerboundTeleportToEntityPacket(final UUID uuid) {
        this.uuid = uuid;
    }
    
    private ServerboundTeleportToEntityPacket(final FriendlyByteBuf buffer) {
        this.uuid = buffer.readUUID();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeUUID(this.uuid);
    }
    
    @Override
    public PacketType<ServerboundTeleportToEntityPacket> type() {
        return GamePacketTypes.SERVERBOUND_TELEPORT_TO_ENTITY;
    }
    
    @Override
    public void handle(final ServerGamePacketListener handler) {
        handler.handleTeleportToEntityPacket(this);
    }
    
    public Entity getEntity(final ServerLevel level) {
        return level.getEntity(this.uuid);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundTeleportToEntityPacket::write, ServerboundTeleportToEntityPacket::new);
    }
}
