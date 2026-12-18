// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.world.level.Level;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetCameraPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetCameraPacket> STREAM_CODEC;
    private final int cameraId;
    
    public ClientboundSetCameraPacket(final Entity cameraEntity) {
        this.cameraId = cameraEntity.getId();
    }
    
    private ClientboundSetCameraPacket(final FriendlyByteBuf buffer) {
        this.cameraId = buffer.readVarInt();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.cameraId);
    }
    
    @Override
    public PacketType<ClientboundSetCameraPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_CAMERA;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetCamera(this);
    }
    
    public Entity getEntity(final Level level) {
        return level.getEntity(this.cameraId);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetCameraPacket::write, ClientboundSetCameraPacket::new);
    }
}
