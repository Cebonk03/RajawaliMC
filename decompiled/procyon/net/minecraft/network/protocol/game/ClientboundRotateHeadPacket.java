// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundRotateHeadPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundRotateHeadPacket> STREAM_CODEC;
    private final int entityId;
    private final byte yHeadRot;
    
    public ClientboundRotateHeadPacket(final Entity entity, final byte yHeadRot) {
        this.entityId = entity.getId();
        this.yHeadRot = yHeadRot;
    }
    
    private ClientboundRotateHeadPacket(final FriendlyByteBuf buffer) {
        this.entityId = buffer.readVarInt();
        this.yHeadRot = buffer.readByte();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        buffer.writeByte(this.yHeadRot);
    }
    
    @Override
    public PacketType<ClientboundRotateHeadPacket> type() {
        return GamePacketTypes.CLIENTBOUND_ROTATE_HEAD;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleRotateMob(this);
    }
    
    public Entity getEntity(final Level level) {
        return level.getEntity(this.entityId);
    }
    
    public float getYHeadRot() {
        return Mth.unpackDegrees(this.yHeadRot);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundRotateHeadPacket::write, ClientboundRotateHeadPacket::new);
    }
}
