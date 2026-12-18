// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetEntityMotionPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundSetEntityMotionPacket> STREAM_CODEC;
    private final int id;
    private final Vec3 movement;
    
    public ClientboundSetEntityMotionPacket(final Entity entity) {
        this(entity.getId(), entity.getDeltaMovement());
    }
    
    public ClientboundSetEntityMotionPacket(final int id, final Vec3 movement) {
        this.id = id;
        this.movement = movement;
    }
    
    private ClientboundSetEntityMotionPacket(final FriendlyByteBuf buffer) {
        this.id = buffer.readVarInt();
        this.movement = buffer.readLpVec3();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.id);
        buffer.writeLpVec3(this.movement);
    }
    
    @Override
    public PacketType<ClientboundSetEntityMotionPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_ENTITY_MOTION;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetEntityMotion(this);
    }
    
    public int getId() {
        return this.id;
    }
    
    public Vec3 getMovement() {
        return this.movement;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetEntityMotionPacket::write, ClientboundSetEntityMotionPacket::new);
    }
}
